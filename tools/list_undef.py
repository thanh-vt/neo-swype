import struct, sys

path = sys.argv[1]
data = open(path, 'rb').read()
(e_shoff,) = struct.unpack_from('<I', data, 0x20)
e_shentsize, e_shnum, e_shstrndx = struct.unpack_from('<HHH', data, 0x2E)
print('file size', hex(len(data)), 'shoff', hex(e_shoff), 'shend', hex(e_shoff + e_shnum * e_shentsize), 'shentsize', e_shentsize)

secs = []
for i in range(e_shnum):
    secs.append(struct.unpack_from('<IIIIIIIIII', data, e_shoff + i * e_shentsize))
dynsym = [s for s in secs if s[1] == 11][0]
dynstr_off = secs[dynsym[6]][4]
undef = []
for off in range(dynsym[4], dynsym[4] + dynsym[5], 16):
    st_name, st_value, st_size, st_info, st_other, st_shndx = struct.unpack_from('<IIIBBH', data, off)
    if st_shndx == 0 and st_name:
        end = data.find(b'\0', dynstr_off + st_name)
        undef.append((data[dynstr_off + st_name:end].decode(), st_info >> 4))
print(len(undef), 'undefined symbols')
print(' '.join(n + ('(W)' if b == 2 else '') for n, b in sorted(undef)))
