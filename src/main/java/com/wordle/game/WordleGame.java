package com.wordle.game;

import com.wordle.dictionary.WordleDictionary;
import com.wordle.dictionary.WordleDictionaryLoader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

public class WordleGame {
    private final WordleDictionary dictionary;
    private final String secretWord;
    private int attemptsLeft;
    private boolean gameOver;
    private boolean win;
    private final List<String> guesses;
    
    public WordleGame(WordleDictionary dictionary) {
        this.dictionary = dictionary;
        this.guesses = new ArrayList<>();
        this.attemptsLeft = 6;
        this.gameOver = false;
        this.win = false;
        this.secretWord = selectRandomWord();
    }
    
    public static void main(String[] args) {
        try (PrintWriter log = new PrintWriter(new FileWriter("wordle.log", StandardCharsets.UTF_8))) {
            log.println("Starting Wordle game");
            
            WordleDictionaryLoader loader = new WordleDictionaryLoader();
            WordleDictionary dictionary = loader.loadDictionary("russian_nouns.txt");
            
            WordleGame game = new WordleGame(dictionary);
            Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8.name());
            
            System.out.println("Добро пожаловать в Wordle!");
            System.out.println("Угадайте слово из 5 букв. У вас 6 попыток.");
            System.out.println("Введите слово или нажмите Enter для подсказки");
            
            while (!game.isGameOver()) {
                System.out.print("> ");
                String input = scanner.nextLine().trim();
                
                if (input.isEmpty()) {
                    String hint = game.getHint();
                    System.out.println("Подсказка: " + hint);
                    log.println("Пользователь запросил подсказку: " + hint);
                    continue;
                }
                
                if (input.length() != 5) {
                    System.out.println("Слово должно состоять из 5 букв!");
                    continue;
                }
                
                try {
                    GameResult result = game.makeGuess(input);
                    System.out.println(result.hint);
                    log.println("Пользователь ввел: " + input + ", результат: " + result.hint);
                    
                    if (result.isWin) {
                        System.out.println("Поздравляем! Вы угадали слово!");
                        break;
                    }
                    
                    if (result.isGameOver) {
                        System.out.println("Игра окончена. Загаданное слово: " + game.getSecretWord());
                        break;
                    }
                    
                    System.out.println("Осталось попыток: " + result.attemptsLeft);
                    
                } catch (IllegalArgumentException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                    log.println("Ошибка: " + e.getMessage());
                }
            }
            
            log.println("Игра завершена. Загаданное слово: " + game.getSecretWord());
            
        } catch (Exception e) {
            System.err.println("Критическая ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private String selectRandomWord() {
        Set<String> words = dictionary.getWords();
        if (words.isEmpty()) {
            throw new IllegalStateException("Dictionary is empty");
        }
        List<String> wordList = new ArrayList<>(words);
        Random random = new Random();
        return wordList.get(random.nextInt(wordList.size()));
    }
    
    public static class GameResult {
        public final String hint;
        public final int attemptsLeft;
        public final boolean isWin;
        public final boolean isGameOver;
        
        public GameResult(String hint, int attemptsLeft, boolean isWin, boolean isGameOver) {
            this.hint = hint;
            this.attemptsLeft = attemptsLeft;
            this.isWin = isWin;
            this.isGameOver = isGameOver;
        }
    }
    
    public GameResult makeGuess(String guess) {
        if (gameOver) {
            throw new IllegalStateException("Game is already over");
        }
        
        String cleanGuess = normalizeInput(guess);
        
        if (cleanGuess.length() != 5) {
            throw new IllegalArgumentException("Word must be 5 letters long");
        }
        
        if (!dictionary.contains(cleanGuess)) {
            throw new IllegalArgumentException("Word is not in dictionary");
        }
        
        guesses.add(cleanGuess);
        attemptsLeft--;
        
        if (cleanGuess.equals(secretWord)) {
            win = true;
            gameOver = true;
            return new GameResult(generateHint(cleanGuess), attemptsLeft, true, true);
        }
        
        if (attemptsLeft <= 0) {
            gameOver = true;
            return new GameResult(generateHint(cleanGuess), 0, false, true);
        }
        
        return new GameResult(generateHint(cleanGuess), attemptsLeft, false, false);
    }
    
    private String normalizeInput(String input) {
        String normalized = input.trim().toLowerCase();
        normalized = normalized.replace('ё', 'е');
        return normalized;
    }
    
    private String generateHint(String guess) {
        StringBuilder hint = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            char guessChar = guess.charAt(i);
            char secretChar = secretWord.charAt(i);
            
            if (guessChar == secretChar) {
                hint.append("+");
            } else if (secretWord.contains(String.valueOf(guessChar))) {
                hint.append("^");
            } else {
                hint.append("-");
            }
        }
        return hint.toString();
    }
    
    public String getHint() {
        if (guesses.isEmpty()) {
            return "Сделайте первую попытку";
        }
        
        String lastGuess = guesses.get(guesses.size() - 1);
        return generateHint(lastGuess);
    }
    
    public boolean isGameOver() {
        return gameOver;
    }
    
    public String getSecretWord() {
        return secretWord;
    }
    
    public int getAttemptsLeft() {
        return attemptsLeft;
    }
}
