package com.swype.android.inputmethod;

import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.provider.UserDictionary;
import android.util.Log;
import com.swype.android.jni.SwypeCore;

/* JADX INFO: loaded from: classes.dex */
public class PhonebookProcessor extends PeriodicTaskRunner.RunnableTask {
    private static final int CONTACT_ID_INDEX = 1;
    private static final long EVERY_DAY = 86400;
    private static final int FAMILY_NAME_INDEX = 3;
    private static final int GIVEN_NAME_INDEX = 2;
    private static final int MAX_TEXT_LENGTH = 80;
    public static final long PHONEBOOK_PROCESSING_TIMEOUT_SECONDS = 86400;
    private static final int VISIBLE_ID_INDEX = 0;

    @Override // com.swype.android.inputmethod.PeriodicTaskRunner.RunnableTask
    public long getRunPeriodMsec() {
        return 86400000L;
    }

    @Override // com.swype.android.inputmethod.PeriodicTaskRunner.RunnableTask
    public String getTaskName() {
        return "PhonebookProcessor";
    }

    @Override // java.lang.Runnable
    public void run() {
        Log.i(ConfigSetting.LOGTAG, "PhonebookProcessor starts");
        try {
            SwypeApplication app = (SwypeApplication) getApplication();
            SwypeCore core = app.getSwypeCore();
            core.onCreateDefault();
            try {
                int count = addContacts(core);
                Log.i(ConfigSetting.LOGTAG, "contacts processed " + count);
                int count2 = addDictionaryWords(core);
                Log.i(ConfigSetting.LOGTAG, "dictionary words processed " + count2);
                core.flushUserDatabase();
                core.onDestroy();
            } catch (Throwable th) {
                core.onDestroy();
                throw th;
            }
        } catch (Throwable t) {
            Log.e(ConfigSetting.LOGTAG, "PhonebookProcessor", t);
        }
        Log.i(ConfigSetting.LOGTAG, "PhonebookProcessor stopped.");
    }

    private Cursor getVisibleContacts() {
        Uri uri = ContactsContract.Contacts.CONTENT_URI;
        String[] projection = {"_id", "display_name"};
        return getContentResolver().query(uri, projection, null, null, "_id ASC");
    }

    private Cursor getStructuredNames() {
        Uri uri = ContactsContract.Data.CONTENT_URI;
        String[] projection = {"_id", "contact_id", "data2", "data3"};
        String[] selectionArgs = {"vnd.android.cursor.item/name"};
        return getContentResolver().query(uri, projection, "mimetype=? AND (data2 NOTNULL OR data3 NOTNULL)", selectionArgs, "contact_id ASC");
    }

    private int addContacts(SwypeCore core) {
        long contactId;
        int count = 0;
        Cursor contacts = getVisibleContacts();
        if (contacts != null) {
            try {
                Cursor names = getStructuredNames();
                if (names != null) {
                    try {
                        names.moveToNext();
                        while (contacts.moveToNext() && !names.isAfterLast()) {
                            long id = contacts.getLong(0);
                            do {
                                contactId = names.getLong(1);
                                if (contactId >= id) {
                                    break;
                                }
                            } while (names.moveToNext());
                            if (contactId == id) {
                                String name = getSafeString(names, 2);
                                if (name != null && name.length() > 0) {
                                    core.importGivenName(name);
                                }
                                String name2 = getSafeString(names, 3);
                                if (name2 != null && name2.length() > 0) {
                                    core.importFamilyName(name2);
                                }
                                count++;
                            }
                        }
                    } finally {
                        names.close();
                    }
                }
                contacts.close();
            } catch (Throwable th) {
                contacts.close();
                throw th;
            }
        }
        return count;
    }

    private int addDictionaryWords(SwypeCore core) {
        Uri uri = UserDictionary.Words.CONTENT_URI;
        String[] projection = {"word"};
        int count = 0;
        Cursor words = getContentResolver().query(uri, projection, null, null, "word COLLATE LOCALIZED ASC");
        if (words != null) {
            while (words.moveToNext()) {
                try {
                    String word = getSafeString(words, 0);
                    core.importDictionaryWord(word);
                    count++;
                } catch (Throwable th) {
                    words.close();
                    throw th;
                }
            }
            words.close();
        }
        return count;
    }

    private static String getSafeString(Cursor cursor, int index) {
        String s = cursor.getString(index);
        if (s != null && s.length() > 80) {
            return s.substring(0, 80);
        }
        return s;
    }
}
