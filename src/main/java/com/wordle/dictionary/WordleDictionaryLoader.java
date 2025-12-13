package com.wordle.dictionary;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class WordleDictionaryLoader {
    
    public WordleDictionary loadDictionary(String filename) {
        WordleDictionary dictionary = new WordleDictionary();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filename), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String word = normalizeWord(line.trim());
                if (word.length() == 5) {
                    dictionary.addWord(word);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading dictionary: " + e.getMessage());
        }
        
        return dictionary;
    }
    
    private String normalizeWord(String word) {
        word = word.toLowerCase();
        word = word.replace('ё', 'е');
        return word;
    }
}
