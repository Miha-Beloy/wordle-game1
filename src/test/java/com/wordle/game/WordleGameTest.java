package com.wordle.game;

import com.wordle.dictionary.WordleDictionary;
import java.util.Set;

public class WordleGameTest {
    
    public static void main(String[] args) {
        testAll();
    }
    
    public static void testAll() {
        System.out.println("=== TESTING WORDLE GAME ===");
        
        testMakeGuessCorrectWord();
        testMakeGuessWrongWord();
        testGameOverAfterSixAttempts();
        testInvalidWordLength();
        testWordNotInDictionary();
        testGetHintBeforeAnyGuess();
        testGetHintAfterGuess();
        testGameOverState();
        
        System.out.println("=== ALL TESTS COMPLETED ===");
    }
    
    private static WordleDictionary createTestDictionary() {
        WordleDictionary dictionary = new WordleDictionary();
        Set<String> words = Set.of("слово", "метро", "парта", "столб", "крона");
        for (String word : words) {
            dictionary.addWord(word);
        }
        return dictionary;
    }
    
    static void testMakeGuessCorrectWord() {
        System.out.println("\n--- Test: guessing correct word ---");
        try {
            WordleDictionary dictionary = createTestDictionary();
            WordleGame game = new WordleGame(dictionary);
            String secret = game.getSecretWord();
            WordleGame.GameResult result = game.makeGuess(secret);
            
            if (result.isWin && result.isGameOver) {
                System.out.println("PASS: Correct word guessed");
            } else {
                System.out.println("FAIL: Expected win");
            }
        } catch (Exception e) {
            System.out.println("FAIL: Exception: " + e.getMessage());
        }
    }
    
    static void testMakeGuessWrongWord() {
        System.out.println("\n--- Test: wrong word ---");
        try {
            WordleDictionary dictionary = createTestDictionary();
            WordleGame game = new WordleGame(dictionary);
            WordleGame.GameResult result = game.makeGuess("метро");
            
            if (!result.isWin && !result.isGameOver && result.attemptsLeft == 5) {
                System.out.println("PASS: Wrong word handled correctly");
            } else {
                System.out.println("FAIL: Wrong word not handled correctly");
            }
        } catch (Exception e) {
            System.out.println("FAIL: Exception: " + e.getMessage());
        }
    }
    
    static void testGameOverAfterSixAttempts() {
        System.out.println("\n--- Test: game over after six attempts ---");
        try {
            WordleDictionary dictionary = createTestDictionary();
            WordleGame game = new WordleGame(dictionary);
            
            for (int i = 0; i < 6; i++) {
                game.makeGuess("метро");
            }
            
            if (game.isGameOver() && game.getAttemptsLeft() == 0) {
                System.out.println("PASS: Game ended after 6 attempts");
            } else {
                System.out.println("FAIL: Game didn't end after 6 attempts");
            }
        } catch (Exception e) {
            System.out.println("FAIL: Exception: " + e.getMessage());
        }
    }
    
    static void testInvalidWordLength() {
        System.out.println("\n--- Test: invalid word length ---");
        try {
            WordleDictionary dictionary = createTestDictionary();
            WordleGame game = new WordleGame(dictionary);
            game.makeGuess("мет");
            System.out.println("FAIL: Expected exception for short word");
        } catch (IllegalArgumentException e) {
            if (e.getMessage().equals("Word must be 5 letters long")) {
                System.out.println("PASS: Correct exception for short word");
            } else {
                System.out.println("FAIL: Wrong exception message: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("FAIL: Unexpected exception: " + e.getMessage());
        }
    }
    
    static void testWordNotInDictionary() {
        System.out.println("\n--- Test: word not in dictionary ---");
        try {
            WordleDictionary dictionary = createTestDictionary();
            WordleGame game = new WordleGame(dictionary);
            game.makeGuess("абвгд");
            System.out.println("FAIL: Expected exception for missing word");
        } catch (IllegalArgumentException e) {
            if (e.getMessage().equals("Word is not in dictionary")) {
                System.out.println("PASS: Correct exception for missing word");
            } else {
                System.out.println("FAIL: Wrong exception message: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("FAIL: Unexpected exception: " + e.getMessage());
        }
    }
    
    static void testGetHintBeforeAnyGuess() {
        System.out.println("\n--- Test: hint before any guess ---");
        try {
            WordleDictionary dictionary = createTestDictionary();
            WordleGame game = new WordleGame(dictionary);
            String hint = game.getHint();
            
            if ("Сделайте первую попытку".equals(hint)) {
                System.out.println("PASS: Correct hint before first attempt");
            } else {
                System.out.println("FAIL: Wrong hint: " + hint);
            }
        } catch (Exception e) {
            System.out.println("FAIL: Exception: " + e.getMessage());
        }
    }
    
    static void testGetHintAfterGuess() {
        System.out.println("\n--- Test: hint after guess ---");
        try {
            WordleDictionary dictionary = createTestDictionary();
            WordleGame game = new WordleGame(dictionary);
            game.makeGuess("метро");
            String hint = game.getHint();
            
            if (hint != null && !hint.isEmpty() && !hint.equals("Сделайте первую попытку")) {
                System.out.println("PASS: Correct hint after guess: " + hint);
            } else {
                System.out.println("FAIL: Wrong hint after guess: " + hint);
            }
        } catch (Exception e) {
            System.out.println("FAIL: Exception: " + e.getMessage());
        }
    }
    
    static void testGameOverState() {
        System.out.println("\n--- Test: state after game over ---");
        try {
            WordleDictionary dictionary = createTestDictionary();
            WordleGame game = new WordleGame(dictionary);
            
            for (int i = 0; i < 6; i++) {
                game.makeGuess("метро");
            }
            
            try {
                game.makeGuess("слово");
                System.out.println("FAIL: Expected exception for move after game over");
            } catch (IllegalStateException e) {
                if (e.getMessage().equals("Game is already over")) {
                    System.out.println("PASS: Correct exception for move after game over");
                } else {
                    System.out.println("FAIL: Wrong exception message: " + e.getMessage());
                }
            }
            
        } catch (Exception e) {
            System.out.println("FAIL: Exception: " + e.getMessage());
        }
    }
}
