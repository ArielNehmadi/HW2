package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;
import java.util.Arrays;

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

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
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

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        File fromFile = new File(fileName); 
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fromFile)); 
        String line;
        String normalizedToken;
        String[] vocabulary = new String[MAX_VOCABULARY_SIZE];
        int curr_voca = 0;
        while ((line = bufferedReader.readLine()) != null) { 
            String[] tokens = line.trim().split("\\s+");
            for (int i = 0; i < tokens.length; i++) {
                normalizedToken = normalizeWord(tokens[i]);
                if (normalizedToken != null && findIndex(vocabulary, normalizedToken) == ELEMENT_NOT_FOUND) {
                    vocabulary[curr_voca] = normalizedToken;
                    curr_voca++;
                    if (curr_voca == MAX_VOCABULARY_SIZE) {
                        bufferedReader.close(); 
                        return vocabulary;
                    }
                }
            }
        }
           
        bufferedReader.close(); 
        return Arrays.copyOf(vocabulary, curr_voca);
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int[][] counts = new int[vocabulary.length][vocabulary.length];
        BufferedReader bufferedReader = new BufferedReader(new FileReader(new File(fileName)));
        String line;
        String normalizedToken1;
        String normalizedToken2;
        int indexOfToken1;
        int indexOfToken2;
        while ((line = bufferedReader.readLine())!= null) {
            String[] tokens = line.trim().split("\\s+");
            for(int i = 0; i<tokens.length-1; i++){
                normalizedToken1 = normalizeWord(tokens[i]);
                normalizedToken2 = normalizeWord(tokens[i+1]);
                if (normalizedToken1 != null && normalizedToken2 != null) {
                    indexOfToken1 = findIndex(vocabulary, normalizedToken1);
                    indexOfToken2 = findIndex(vocabulary, normalizedToken2);
                    if (indexOfToken1 != ELEMENT_NOT_FOUND && indexOfToken2 != ELEMENT_NOT_FOUND) {
                        counts[indexOfToken1][indexOfToken2]++;
                    }
                }

            }       
        }
        bufferedReader.close();
        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        // create\override the 2 files you want to write into 
        BufferedWriter bufferedWriterVoc = new BufferedWriter(new FileWriter(new File(fileName + VOC_FILE_SUFFIX)));
        BufferedWriter bufferedWriterCounts = new BufferedWriter(new FileWriter(new File(fileName + COUNTS_FILE_SUFFIX)));
        // write the second line for .voc
        bufferedWriterVoc.write(String.format("%d words\n",mVocabulary.length));
        
        // create a loop for mVocabulary
        for(int i = 0; i < mVocabulary.length;i++){
            // write the rest of the lines with the correct syntax
            bufferedWriterVoc.write(String.format("%d,%s\n",i,mVocabulary[i]));
        }

        // create a loop for mbigram
        for(int i = 0; i < mBigramCounts.length;i++){
            for(int j = 0; j < mBigramCounts[i].length; j++){
            // write the rest of the lines with the correct syntax
                if (mBigramCounts[i][j]!=0) {
                    bufferedWriterCounts.write(String.format("%d,%d:%d\n",i,j,mBigramCounts[i][j]));    
                } 
            }
        } 
        
        bufferedWriterVoc.close();
        bufferedWriterCounts.close();
 
    }   

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        BufferedReader bufferedReaderVoc = new BufferedReader(new FileReader(new File(fileName + VOC_FILE_SUFFIX)));
        BufferedReader bufferedReaderCounts = new BufferedReader(new FileReader(new File(fileName + COUNTS_FILE_SUFFIX))); 
        int vLen = Integer.parseInt(bufferedReaderVoc.readLine().trim().split("\\s+")[0]);        mVocabulary = new String[vLen];
        mBigramCounts = new int[vLen][vLen];
        String line;
        String[] tokeStrings ;
        int mV_index;
        String mV_String;
        for(int i = 0; i<vLen;i++){
            line = bufferedReaderVoc.readLine();
            tokeStrings = line.trim().split(",",2);
            mV_index = Integer.parseInt(tokeStrings[0]);
            mV_String = tokeStrings[1];
            mVocabulary[mV_index] = mV_String;
        }
        
        while ((line=bufferedReaderCounts.readLine())!=null) {
            tokeStrings = line.trim().split("[,:]");
            int i = Integer.parseInt(tokeStrings[0]);
            int j = Integer.parseInt(tokeStrings[1]);
            mBigramCounts[i][j] = Integer.parseInt(tokeStrings[2]);
        }
        bufferedReaderCounts.close();
        bufferedReaderVoc.close();
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        //handle empty string
        if (sentence.isEmpty()) return true;    
        // handle single word
        String[] listStrings = sentence.split(" ");
        if (listStrings.length==1) {
            if(findIndex(mVocabulary, listStrings[0])!=ELEMENT_NOT_FOUND){
                return true;    
            } 
            else return false;
        }

        //iterate through sentance and check the pairs 
        for(int i = 0; i<listStrings.length-1;i++){
            int firstWordindex = findIndex(mVocabulary, listStrings[i]);
            int secondWordindex = findIndex(mVocabulary, listStrings[i+1]);
            if(firstWordindex == ELEMENT_NOT_FOUND || secondWordindex == ELEMENT_NOT_FOUND) return false;
            if(mBigramCounts[firstWordindex][secondWordindex]==0) return false;
        }
        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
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
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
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
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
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
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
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
