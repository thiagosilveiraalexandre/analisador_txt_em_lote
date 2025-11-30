import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class BatchTextAnalyzer {
    
    // Inner class to store results
    static class AnalysisResult {
        String fileName;
        int totalWords;
        int totalSentences;
        int uniqueWords;
        double wordsPerSentence;
        double lexicalDiversity;
        String longestWord;
        int longestWordLength;
        String shortestMeaningfulWord;
        int shortestWordLength;
        String mostCommonFunctionalWord;
        double meaningfulWordsPercentage;
        int totalMeaningfulWords;
        int totalFunctionalWords;
        int averageWordLength;
        double meaningfulWordsDiversity;
        int uniqueMeaningfulWords;
        
        public AnalysisResult(String fileName, int totalWords, int totalSentences,
                            int uniqueWords, double wordsPerSentence, 
                            double lexicalDiversity, String longestWord, int longestWordLength,
                            String shortestMeaningfulWord, int shortestWordLength,
                            String mostCommonFunctionalWord, double meaningfulWordsPercentage,
                            int totalMeaningfulWords, int totalFunctionalWords, int averageWordLength,
                            double meaningfulWordsDiversity, int uniqueMeaningfulWords) {
            this.fileName = fileName;
            this.totalWords = totalWords;
            this.totalSentences = totalSentences;
            this.uniqueWords = uniqueWords;
            this.wordsPerSentence = wordsPerSentence;
            this.lexicalDiversity = lexicalDiversity;
            this.longestWord = longestWord;
            this.longestWordLength = longestWordLength;
            this.shortestMeaningfulWord = shortestMeaningfulWord;
            this.shortestWordLength = shortestWordLength;
            this.mostCommonFunctionalWord = mostCommonFunctionalWord;
            this.meaningfulWordsPercentage = meaningfulWordsPercentage;
            this.totalMeaningfulWords = totalMeaningfulWords;
            this.totalFunctionalWords = totalFunctionalWords;
            this.averageWordLength = averageWordLength;
            this.meaningfulWordsDiversity = meaningfulWordsDiversity;
            this.uniqueMeaningfulWords = uniqueMeaningfulWords;
        }
    }
    
    // Helper class for word analysis
    static class WordAnalysis {
        String longestWord;
        int longestWordLength;
        String shortestWord;
        int shortestWordLength;
        int averageLength;
        
        public WordAnalysis(String longestWord, int longestLength, String shortestWord, int shortestLength, int averageLength) {
            this.longestWord = longestWord;
            this.longestWordLength = longestLength;
            this.shortestWord = shortestWord;
            this.shortestWordLength = shortestLength;
            this.averageLength = averageLength;
        }
    }
    
    // Functional words to ignore (articles, prepositions, etc.) in multiple languages
    private static final Set<String> FUNCTIONAL_WORDS = createFunctionalWordsList();
    
    private static Set<String> createFunctionalWordsList() {
        Set<String> functionalWords = new HashSet<>();
        
        // 📚 PORTUGUÊS BRASILEIRO
        // Artigos
        Collections.addAll(functionalWords, "o", "a", "os", "as", "um", "uma", "uns", "umas");
        
        // Preposições essenciais + combinações
        Collections.addAll(functionalWords, "de", "do", "da", "dos", "das", "em", "no", "na", "nos", "nas");
        Collections.addAll(functionalWords, "por", "pelo", "pela", "pelos", "pelas", "para", "pra");
        Collections.addAll(functionalWords, "com", "sem", "sob", "sobre", "entre", "até", "ante", "após");
        
        // Conjunções coordenativas e subordinativas
        Collections.addAll(functionalWords, "e", "ou", "mas", "porém", "contudo", "entretanto", "todavia");
        Collections.addAll(functionalWords, "que", "se", "como", "quando", "onde", "porque", "pois", "embora");
        
        // Pronomes pessoais
        Collections.addAll(functionalWords, "eu", "tu", "ele", "ela", "nós", "vós", "eles", "elas");
        Collections.addAll(functionalWords, "me", "te", "se", "nos", "vos", "lhe", "lhes");
        
        // Advérbios muito comuns
        Collections.addAll(functionalWords, "não", "sim", "já", "ainda", "sempre", "nunca", "também", "só");
        Collections.addAll(functionalWords, "aqui", "ali", "lá", "aí", "cá", "longe", "perto");
        
        // Verbos auxiliares (formas conjugadas)
        Collections.addAll(functionalWords, "é", "são", "era", "eram", "foi", "foram", "ser", "estar");
        Collections.addAll(functionalWords, "tem", "tinha", "ter", "há", "havia", "vai", "vão", "ir");
        
        // 🌎 ESPAÑOL
        Collections.addAll(functionalWords, "el", "la", "los", "las", "un", "una", "unos", "unas");
        Collections.addAll(functionalWords, "y", "o", "pero", "con", "sin", "entre", "hasta", "por", "para");
        Collections.addAll(functionalWords, "que", "como", "cuando", "donde", "porque", "si");
        Collections.addAll(functionalWords, "yo", "tú", "él", "ella", "nosotros", "vosotros", "ellos", "ellas");
        Collections.addAll(functionalWords, "me", "te", "se", "nos", "os", "le", "les");
        
        // 🇺🇸 ENGLISH  
        Collections.addAll(functionalWords, "the", "a", "an", "and", "or", "but", "in", "on", "at", "to");
        Collections.addAll(functionalWords, "for", "of", "with", "by", "from", "as", "is", "are", "was", "were");
        Collections.addAll(functionalWords, "be", "been", "have", "has", "had", "do", "does", "did");
        Collections.addAll(functionalWords, "i", "you", "he", "she", "it", "we", "they", "me", "him", "her", "us", "them");
        Collections.addAll(functionalWords, "this", "that", "these", "those", "my", "your", "his", "her", "its", "our", "their");
        
        return functionalWords;
    }
    
    public static void main(String[] args) {
        String textsFolder = "texts";
        
        try {
            List<Path> files = Files.list(Paths.get(textsFolder))
                .filter(p -> p.toString().endsWith(".txt"))
                .collect(Collectors.toList());
            
            if (files.isEmpty()) {
                System.out.println("No .txt files found in 'texts' folder");
                return;
            }
            
            System.out.println("=== ADVANCED LEXICAL ANALYSIS ===\n");
            System.out.printf("📁 Analyzing %d files...\n\n", files.size());
            System.out.println("🔍 Criteria: Ignoring " + FUNCTIONAL_WORDS.size() + " functional words\n");
            
            List<AnalysisResult> results = new ArrayList<>();
            
            for (Path file : files) {
                try {
                    AnalysisResult result = analyzeFile(file);
                    results.add(result);
                } catch (Exception e) {
                    System.out.println("❌ Error analyzing: " + file.getFileName());
                }
            }
            
            generateComparativeReport(results);
            
        } catch (IOException e) {
            System.out.println("❌ Error accessing folder: " + e.getMessage());
        }
    }
    
    public static AnalysisResult analyzeFile(Path file) throws IOException {
        String content = Files.readString(file);
        String fileName = file.getFileName().toString();
        
        String[] wordsArray = content.split("\\W+");
        String[] sentences = content.split("[.!?]+");
        
        // Filter non-empty words and convert to lowercase
        List<String> words = Arrays.stream(wordsArray)
            .filter(p -> p.length() > 0)
            .map(String::toLowerCase)
            .collect(Collectors.toList());
        
        if (words.isEmpty()) {
            return createEmptyResult(fileName);
        }
        
        // Separate meaningful words from functional words
        List<String> meaningfulWords = words.stream()
            .filter(p -> !FUNCTIONAL_WORDS.contains(p))
            .collect(Collectors.toList());
            
        List<String> functionalWords = words.stream()
            .filter(FUNCTIONAL_WORDS::contains)
            .collect(Collectors.toList());
        
        // Statistics
        int totalWords = words.size();
        int totalMeaningfulWords = meaningfulWords.size();
        int totalFunctionalWords = functionalWords.size();
        int totalSentences = sentences.length;
        int uniqueWords = (int) words.stream().distinct().count();
        int uniqueMeaningfulWords = (int) meaningfulWords.stream().distinct().count();
        
        // Complexity calculations
        double wordsPerSentence = totalSentences > 0 ? (double) totalWords / totalSentences : 0;
        double lexicalDiversity = (double) uniqueWords / totalWords * 100;
        double meaningfulWordsPercentage = (double) totalMeaningfulWords / totalWords * 100;
        double meaningfulWordsDiversity = totalMeaningfulWords > 0 ? 
            (double) uniqueMeaningfulWords / totalMeaningfulWords * 100 : 0;
        
        // Word analysis
        WordAnalysis wordAnalysis = analyzeMeaningfulWords(meaningfulWords);
        String mostCommonFunctionalWord = findMostCommonWord(functionalWords);
        
        return new AnalysisResult(
            fileName, totalWords, totalSentences, uniqueWords,
            wordsPerSentence, lexicalDiversity, wordAnalysis.longestWord, 
            wordAnalysis.longestWordLength, wordAnalysis.shortestWord, wordAnalysis.shortestWordLength,
            mostCommonFunctionalWord, meaningfulWordsPercentage, totalMeaningfulWords, 
            totalFunctionalWords, wordAnalysis.averageLength, meaningfulWordsDiversity,
            uniqueMeaningfulWords
        );
    }
    
    private static WordAnalysis analyzeMeaningfulWords(List<String> meaningfulWords) {
        if (meaningfulWords.isEmpty()) {
            return new WordAnalysis("N/A", 0, "N/A", 0, 0);
        }
        
        String longestWord = meaningfulWords.stream()
            .max(Comparator.comparingInt(String::length))
            .get();
            
        String shortestWord = meaningfulWords.stream()
            .filter(p -> p.length() >= 2)
            .min(Comparator.comparingInt(String::length))
            .orElse("N/A");
        
        int averageLength = (int) meaningfulWords.stream()
            .mapToInt(String::length)
            .average()
            .orElse(0);
            
        return new WordAnalysis(
            longestWord, longestWord.length(),
            shortestWord, shortestWord.equals("N/A") ? 0 : shortestWord.length(),
            averageLength
        );
    }
    
    private static String findMostCommonWord(List<String> words) {
        if (words.isEmpty()) return "N/A";
        
        return words.stream()
            .collect(Collectors.groupingBy(p -> p, Collectors.counting()))
            .entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .get()
            .getKey();
    }
    
    private static AnalysisResult createEmptyResult(String fileName) {
        return new AnalysisResult(fileName, 0, 0, 0, 0, 0, "N/A", 0, "N/A", 0, "N/A", 0, 0, 0, 0, 0, 0);
    }
    
    public static void generateComparativeReport(List<AnalysisResult> results) {
        // Sort by meaningful words percentage
        results.sort((a, b) -> Double.compare(b.meaningfulWordsPercentage, a.meaningfulWordsPercentage));
        
        System.out.println("📊 COMPARATIVE ANALYSIS REPORT");
        System.out.println("=" .repeat(130));
        System.out.printf("%-15s | %-6s | %-6s | %-7s | %-5s | %-12s | %-12s | %-8s%n",
            "FILE", "TOTAL", "MEANING", "UNIQUE", "MEAN%", "LONGEST", "SHORTEST", "FUNC COMMON");
        System.out.println("-".repeat(130));
        
        for (AnalysisResult result : results) {
            System.out.printf("%-15s | %-6d | %-6d | %-7d | %-4.0f%% | %-12s | %-12s | %-8s%n",
                formatFileName(result.fileName),
                result.totalWords, result.totalMeaningfulWords, result.uniqueWords,
                result.meaningfulWordsPercentage,
                formatWord(result.longestWord),
                formatWord(result.shortestMeaningfulWord),
                result.mostCommonFunctionalWord);
        }
        
        // General statistics
        System.out.println("\n📈 GENERAL STATISTICS:");
        
        if (results.isEmpty()) {
            System.out.println("No results to display.");
            return;
        }
        
        // Largest file
        AnalysisResult largestFile = results.stream()
            .max(Comparator.comparingInt(r -> r.totalWords))
            .get();
        System.out.printf("📁 Largest file: %s (%d words, %d meaningful)%n", 
            largestFile.fileName, largestFile.totalWords, largestFile.totalMeaningfulWords);
        
        // Richest vocabulary text
        AnalysisResult richestText = results.get(0);
        System.out.printf("🎯 Richest text: %s (%.0f%% meaningful words)%n", 
            richestText.fileName, richestText.meaningfulWordsPercentage);
        
        // Longest meaningful words
        System.out.println("\n🔍 LONGEST MEANINGFUL WORDS:");
        results.stream()
            .filter(r -> !r.longestWord.equals("N/A"))
            .sorted((a, b) -> Integer.compare(b.longestWordLength, a.longestWordLength))
            .forEach(r -> System.out.printf("   %s: \"%s\" (%d letters)%n", 
                r.fileName, r.longestWord, r.longestWordLength));
        
        // Shortest meaningful words
        System.out.println("\n📝 SHORTEST MEANINGFUL WORDS:");
        results.stream()
            .filter(r -> !r.shortestMeaningfulWord.equals("N/A"))
            .sorted((a, b) -> Integer.compare(a.shortestWordLength, b.shortestWordLength))
            .forEach(r -> System.out.printf("   %s: \"%s\" (%d letters)%n", 
                r.fileName, r.shortestMeaningfulWord, r.shortestWordLength));
        
        // Most common functional words
        System.out.println("\n⚡ MOST COMMON FUNCTIONAL WORDS:");
        results.stream()
            .filter(r -> !r.mostCommonFunctionalWord.equals("N/A"))
            .forEach(r -> System.out.printf("   %s: \"%s\" (%d functional words total)%n", 
                r.fileName, r.mostCommonFunctionalWord, r.totalFunctionalWords));
        
        // Overall averages
        double averageMeaningful = results.stream()
            .mapToDouble(r -> r.meaningfulWordsPercentage)
            .average()
            .orElse(0);
            
        System.out.printf("\n📊 OVERALL AVERAGE: %.0f%% meaningful words%n", averageMeaningful);
        
        // Language detection summary
        System.out.println("\n🌍 LANGUAGE ANALYSIS:");
        detectLanguages(results);
    }
    
    private static void detectLanguages(List<AnalysisResult> results) {
        Map<String, Integer> languageDistribution = new HashMap<>();
        
        for (AnalysisResult result : results) {
            String detectedLanguage = detectLanguage(result.mostCommonFunctionalWord, result.totalWords);
            languageDistribution.put(detectedLanguage, languageDistribution.getOrDefault(detectedLanguage, 0) + 1);
        }
        
        languageDistribution.forEach((language, count) -> {
            System.out.printf("   %s: %d files%n", language, count);
        });
    }
    
    private static String detectLanguage(String mostCommonFunctional, int totalWords) {
        if (mostCommonFunctional.equals("N/A") || totalWords == 0) return "Unknown";
        
        // Simple language detection based on common functional words
        if (mostCommonFunctional.equals("the") || mostCommonFunctional.equals("and")) return "English";
        if (mostCommonFunctional.equals("de") || mostCommonFunctional.equals("e")) return "Portuguese";
        if (mostCommonFunctional.equals("el") || mostCommonFunctional.equals("y")) return "Spanish";
        if (mostCommonFunctional.equals("que") || mostCommonFunctional.equals("y")) return "Spanish/Portuguese";
        
        return "Mixed/Unknown";
    }
    
    private static String formatFileName(String name) {
        return name.length() > 15 ? name.substring(0, 12) + "..." : name;
    }
    
    private static String formatWord(String word) {
        if (word.equals("N/A")) return "N/A";
        return word.length() > 10 ? word.substring(0, 8) + ".." : word;
    }
}