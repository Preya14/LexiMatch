import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Plagiarism Similarity Checker (LCS Based) ===");
        System.out.println();
        System.out.println("Enter two texts to compare similarity.");
        System.out.println("Example:");
        System.out.println("Text 1: Data structures are important");
        System.out.println("Text 2: Data structures are very important\n");

        System.out.println("1. Enter text manually");
        System.out.println("2. Compare text files");
        int choice = sc.nextInt();
        sc.nextLine();

        String text1 = "";
        String text2 = "";

        if (choice == 1) {
            System.out.println("Enter First Text:");
            System.out.println("------------------");
            text1 = sc.nextLine();

            System.out.println("\nEnter Second Text:");
            System.out.println("------------------");
            text2 = sc.nextLine();
        } else if (choice == 2) {
            System.out.println("Enter path of first file:");
            text1 = FileHandler.readFile(sc.nextLine());

            System.out.println("Enter path of second file:");
            text2 = FileHandler.readFile(sc.nextLine());
        }

        text1 = Preprocessor.cleanText(text1);
        text2 = Preprocessor.cleanText(text2);

        String[] words1 = Preprocessor.toWords(text1);
        String[] words2 = Preprocessor.toWords(text2);

        List<String> lcs = LCS.findLCS(words1, words2);
        double similarity = LCS.similarity(words1, words2, lcs.size());

        System.out.println("\n===== RESULT =====");
        System.out.println("Similarity: " + String.format("%.2f", similarity) + "%");
        System.out.println("Common Words (LCS): " + lcs);
        System.out.println("==================");
        System.out.println("\nNote: Higher percentage means higher similarity.");

        sc.close();
    }
}
