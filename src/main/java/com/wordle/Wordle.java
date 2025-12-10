package main.java.com.wordle;

import main.java.com.wordle.dictionary.WordleDictionary;
import main.java.com.wordle.dictionary.WordleDictionaryLoader;
import main.java.com.wordle.game.WordleGame;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Wordle {
    public static void main(String[] args) {
        try (PrintWriter log = new PrintWriter(new FileWriter("wordle.log", StandardCharsets.UTF_8))) {
            log.println("Starting Wordle game");

            WordleDictionaryLoader loader = new WordleDictionaryLoader();
            WordleDictionary dictionary = loader.loadDictionary("russian_nouns.txt");

            WordleGame game = new WordleGame(dictionary);
            Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8.name());

            System.out.println("Welcome to Wordle!");
            System.out.println("Guess a 5-letter word. You have 6 attempts.");
            System.out.println("Enter a word or press Enter for a hint");

            while (!game.isGameOver()) {
                System.out.print("> ");
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    String hint = game.getHint();
                    System.out.println("Hint: " + hint);
                    log.println("User requested hint: " + hint);
                    continue;
                }

                if (input.length() != 5) {
                    System.out.println("Word must be 5 letters long!");
                    continue;
                }

                try {
                    WordleGame.GameResult result = game.makeGuess(input);
                    System.out.println(result.hint);
                    log.println("User entered: " + input + ", result: " + result.hint);

                    if (result.isWin) {
                        System.out.println("Congratulations! You guessed the word!");
                        break;
                    }

                    if (result.isGameOver) {
                        System.out.println("Game over. The word was: " + game.getSecretWord());
                        break;
                    }

                    System.out.println("Attempts left: " + result.attemptsLeft);

                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                    log.println("Error: " + e.getMessage());
                }
            }

            log.println("Game ended. Secret word: " + game.getSecretWord());

        } catch (Exception e) {
            System.err.println("Critical error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}