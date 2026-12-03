package il.ac.tau.cs.software1.bigram;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.Scanner;
import java.util.concurrent.StructuredTaskScope.FailedException;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    //
    // Helper methods - already implemented for you. Use them!
    //

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     * - a token with at least one English letter -> the token in lowercase
     * - a token made only of digits (an integer) -> SOME_NUM
     * - anything else is not a legal word -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * 
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    //
    // Questions 1 - 5: implement these
    //

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        File file = new File(fileName);
        String[] vocab = new String[MAX_VOCABULARY_SIZE];
        int count = 0;
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNext()) {
                String word = scanner.next();
                word = normalizeWord(word);
                if (count >= MAX_VOCABULARY_SIZE) {
                    break;
                }
                boolean doesExist = false;
                for (int i = 0; i < count; i++) {
                    if (vocab[i].equals(word)) {
                        doesExist = true;
                    }
                }
                if (!doesExist) {
                    vocab[count] = word;
                    count++;
                }
            }
            String[] ans = new String[count];
            for (int i = 0; i < count; i++) {
                ans[i] = vocab[i];
            }
            return ans;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int[][] counts = new int[vocabulary.length][vocabulary.length];
        File file = new File(fileName);
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] words = line.split(" ");
                int prev = -1;
                for (int ind = 0; ind < words.length; ind++) {
                    String word = normalizeWord(words[ind]);
                    int curr = -1;
                    for (int i = 0; i < vocabulary.length; i++) {
                        if (vocabulary[i].equals(word)) {
                            curr = i;
                            break;
                        }
                    }
                    if (prev != -1 && curr != -1) {
                        counts[prev][curr]++;
                    }
                    prev = curr;
                }

            }

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return counts;

    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName + VOC_FILE_SUFFIX))) {
            writer.println(mVocabulary.length + " words");
            for (int i = 0; i < mVocabulary.length; i++) {
                writer.println(i + "," + mVocabulary[i]);
            }
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX))) {
            for (int i = 0; i < mVocabulary.length; i++) {
                for (int j = 0; j < mVocabulary.length; j++) {
                    if (mBigramCounts[i][j] != 0) {
                        writer.println(i + "," + j + ":" + mBigramCounts[i][j]);
                    }
                }
            }
        }
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        File file = new File(fileName + VOC_FILE_SUFFIX);
        String[] vocabulary = null;
        try (Scanner scanner = new Scanner(file)) {
            if (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] splited = line.split(",");
                vocabulary = new String[Integer.parseInt(splited[0], 10)];

            }
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] splited = line.split(" ");
                vocabulary[Integer.parseInt(splited[0], 10)] = splited[1];
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        mVocabulary = vocabulary;
        File secFile = new File(fileName + COUNTS_FILE_SUFFIX);
        int[][] counts = new int[vocabulary.length][vocabulary.length];
        try (Scanner scanner = new Scanner(secFile)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] splited1 = line.split(",");
                String[] splited2 = splited1[1].split(":");
                counts[Integer.parseInt(splited1[0], 10)][Integer.parseInt(splited2[0], 10)] = Integer
                        .parseInt(splited2[1], 10);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        mBigramCounts = counts;
    }

    /*
     * @pre: sentence is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: each two words in the sentence are separated with a single space
     * 
     * @post: if sentence is probable, according to the model, $ret = true, else,
     * $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence.isEmpty()) {
            return true;
        }
        int prev = -1;
        int curr = -1;
        boolean foundWord = false;
        String[] splitedSentence = sentence.split(" ");
        for (int i = 0; i < splitedSentence.length; i++) {
            foundWord = false;
            for (int j = 0; j < mVocabulary.length; j++) {
                if (mVocabulary[j].equals(splitedSentence[i])) {
                    curr = j;
                    foundWord = true;
                    break;
                }
            }
            if (!foundWord) {
                return false;
            } else if (prev != -1 && curr != -1) {
                if (mBigramCounts[prev][curr] == 0) {
                    return false;
                }
            }
            prev = curr;
        }

        return true;
    }

    //
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    //

    /*
     * @pre: word is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of
     * word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words
     * does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the word with the lowest vocabulary index that appears most
     * frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * 
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise
     * calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = w implies that w is the word with the largest
     * cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
