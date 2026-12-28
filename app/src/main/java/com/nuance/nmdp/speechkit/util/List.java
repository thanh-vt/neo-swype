package com.nuance.nmdp.speechkit.util;

import com.nuance.nmdp.speechkit.oem.OemList;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public final class List extends OemList {

    public final class Iterator extends OemList.OemListIterator {
        public Iterator(List list) {
            super(list);
        }
    }

    public List() {
        super(0);
    }

    private List(int initialCapacity) {
        super(initialCapacity);
    }

    public Iterator iterator() {
        return new Iterator(this);
    }

    public List copy() {
        int size = size();
        List copy = new List(size);
        Iterator it = iterator();
        while (it.hasMore()) {
            copy.add(it.next());
        }
        return copy;
    }

    public Vector toVector() {
        Vector v = new Vector(size());
        Iterator it = iterator();
        while (it.hasMore()) {
            v.addElement(it.next());
        }
        return v;
    }
}
