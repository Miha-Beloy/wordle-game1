package com.wordle.dictionary;

import java.util.HashSet;
import java.util.Set;

public class WordleDictionary {
    private final Set<String> words;
    
    public WordleDictionary() {
        this.words = new HashSet<>();
    }
    
    public void addWord(String word) {
        if (word != null && !word.trim().isEmpty()) {
            words.add(word.toLowerCase().trim());
        }
    }
    
    public boolean contains(String word) {
        return words.contains(word.toLowerCase().trim());
    }
    
    public Set<String> getWords() {
        return new HashSet<>(words);
    }
    
    public int size() {
        return words.size();
    }
}
