package com.nuance.nmdp.speechkit;

/* JADX INFO: loaded from: classes.dex */
final class RecognitionImpl implements Recognition {
    private String[] _results;
    private int[] _scores;
    private String _suggestion;

    class ResultImpl implements Recognition.Result {
        private final int _score;
        private final String _text;

        ResultImpl(String text, int score) {
            this._text = text;
            this._score = score;
        }

        @Override // com.nuance.nmdp.speechkit.Recognition.Result
        public int getScore() {
            return this._score;
        }

        @Override // com.nuance.nmdp.speechkit.Recognition.Result
        public String getText() {
            return this._text;
        }
    }

    public RecognitionImpl(String[] results, int[] scores, String suggestion) {
        if (results != null) {
            this._results = results;
        } else {
            this._results = new String[0];
        }
        if (scores != null) {
            this._scores = scores;
        } else {
            this._scores = new int[0];
        }
        this._suggestion = suggestion;
    }

    @Override // com.nuance.nmdp.speechkit.Recognition
    public String getSuggestion() {
        return this._suggestion;
    }

    @Override // com.nuance.nmdp.speechkit.Recognition
    public int getResultCount() {
        return this._scores.length;
    }

    @Override // com.nuance.nmdp.speechkit.Recognition
    public Recognition.Result getResult(int index) {
        if (index < 0 || index >= this._scores.length) {
            throw new IndexOutOfBoundsException("index must be >= 0 and < getResultCount().");
        }
        return new ResultImpl(this._results[index], this._scores[index]);
    }
}
