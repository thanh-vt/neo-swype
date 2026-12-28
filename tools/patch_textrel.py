"""Remove the single text relocation (DT_TEXTREL) from libSwypeCore.3.26.92.39125.so.

Android 6.0+ refuses to dlopen() libraries with text relocations when the app's
targetSdkVersion >= 23 ("dlopen failed: ... has text relocations").

The library contains exactly one relocation inside the read-only segment: the
literal pool word used by the __cxa_finalize(&__dso_handle) stub registered in
.fini_array.  We rewrite that stub to compute &__dso_handle PC-relatively, turn
the relocation into R_ARM_NONE and drop the DT_TEXTREL dynamic tag.

The script verifies the exact original bytes before patching and is idempotent.
Usage: python tools/patch_textrel.py <path-to-so> [<path-to-so> ...]
"""
import os
import shutil
import struct
import sys

STUB = 0x4B168              # fini stub address (== file offset, segment 0 maps 1:1)
LITERAL = 0x4B174           # literal pool word with the R_ARM_RELATIVE relocation
DSO_HANDLE = 0x2638E0       # &__dso_handle
REL_ENTRY = 0x4191C         # first .rel.dyn entry -> (0x4b174, R_ARM_RELATIVE)
DYN_TEXTREL = 0x11A7E0      # .dynamic entry DT_TEXTREL
DYN_NEXT = 0x11A7E8         # following entry (DT_RELCOUNT)

ORIG = {
    STUB + 0: 0xE28F0004,   # add r0, pc, #4
    STUB + 4: 0xE5900000,   # ldr r0, [r0]
    LITERAL: DSO_HANDLE,
    REL_ENTRY: LITERAL,
    REL_ENTRY + 4: 0x17,    # R_ARM_RELATIVE
    DYN_TEXTREL: 22,        # DT_TEXTREL
    DYN_TEXTREL + 4: 0,
    DYN_NEXT: 0x6FFFFFFA,   # DT_RELCOUNT
}

NEW_LITERAL = (DSO_HANDLE - (STUB + 4 + 8)) & 0xFFFFFFFF  # add r0, pc, r0 (pc = insn + 8)


def u32(buf, off):
    return struct.unpack_from('<I', buf, off)[0]


def put(buf, off, val):
    struct.pack_into('<I', buf, off, val)


def patch(path):
    buf = bytearray(open(path, 'rb').read())
    if u32(buf, STUB) == 0xE59F0004 and u32(buf, LITERAL) == NEW_LITERAL:
        print('[skip] already patched:', path)
        return
    for off, val in ORIG.items():
        if u32(buf, off) != val:
            raise SystemExit('[error] unexpected bytes at %#x in %s (got %#x, want %#x)'
                             % (off, path, u32(buf, off), val))
    relcount_val = u32(buf, DYN_NEXT + 4)

    backup = path + '.orig'
    backup_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'native-orig')
    os.makedirs(backup_dir, exist_ok=True)
    backup = os.path.join(backup_dir, os.path.basename(path))
    if not os.path.exists(backup):
        shutil.copy2(path, backup)

    put(buf, STUB + 0, 0xE59F0004)          # ldr r0, [pc, #4]   -> r0 = literal
    put(buf, STUB + 4, 0xE08F0000)          # add r0, pc, r0     -> r0 = &__dso_handle
    put(buf, LITERAL, NEW_LITERAL)
    put(buf, REL_ENTRY + 4, 0)              # R_ARM_NONE
    put(buf, DYN_TEXTREL, 0x6FFFFFFA)       # move DT_RELCOUNT up over DT_TEXTREL
    put(buf, DYN_TEXTREL + 4, relcount_val)
    put(buf, DYN_NEXT, 0)                   # DT_NULL
    put(buf, DYN_NEXT + 4, 0)
    open(path, 'wb').write(buf)
    print('[ok] patched:', path, '(backup:', backup + ')')


if __name__ == '__main__':
    for p in sys.argv[1:]:
        patch(p)
