/**
 * Author: Jonathan Vu, Harman Sandhu, MINGCHUN KAO
 */

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Genome {
    // Target string
    public static String target = "PAULO LICCIARDI BARRETO";

    private static final char[] ALPHABET = buildAlphabet();
    private static final Random RNG = new Random();

    private final double mutationRate;
    private final ArrayList<Character> genes;

    private static char[] buildAlphabet() {
        // A-Z, space, hyphen apostrophe
        char[] a = new char[26 + 3];
        int idx = 0;
        for(char c = 'A'; c <= 'Z'; c++) a[idx++] = c;
        a[idx++] = ' ';
        a[idx++] = '-';
        a[idx] = '\'';
        return a;
    }

    /**
     *
     * @param mutationRate initializes Genome with "A"
     */
    public Genome(double mutationRate) {
        if(mutationRate < 0.0 || mutationRate > 1.0) {
            throw new IllegalArgumentException("mutationRate must be between 0 and 1 inclusive.");
        }
        this.mutationRate = mutationRate;
        this.genes = new ArrayList<>();
        this.genes.add('A');
    }
    // copy constructor creates a clone of another genome
    public Genome(Genome gene) {
        this.mutationRate = gene.mutationRate;
        this.genes = new ArrayList<>(gene.genes);
    }

    public void mutate() {
        if (RNG.nextDouble() < mutationRate) {
            int pos = RNG.nextInt(genes.size() + 1);  // allows to insert at end
            genes.add(pos, randomChar());
        }

        if (genes.size() >= 2 && RNG.nextDouble() < mutationRate) {
            int pos = RNG.nextInt(genes.size());
            genes.remove(pos);
        }

        for (int i = 0; i < genes.size(); i++) {
            if(RNG.nextDouble() < mutationRate) {
                genes.set(i, randomChar());
            }
        }
    }
    public void crossover(Genome other) {
        ArrayList<Character> newGenes = new ArrayList<>();

        List<Character> p1 = this.genes;
        List<Character> p2 = other.genes;

        int minLen = Math.min(p1.size(), p2.size());
        int maxLen = Math.max(p1.size(), p2.size());

        for (int i = 0; i < maxLen; i++) {
            boolean chooseFirst = RNG.nextBoolean();
            List<Character> chosen = chooseFirst ? p1 : p2;

            if (i < chosen.size()) {
                newGenes.add(chosen.get(i));
            } else {
                break;
            }
        }
        // if somehow ends up empty (shouldn't happen) with default 'A'
        if (newGenes.isEmpty()) {
            newGenes.add('A');
        }
        // replace old list
        this.genes.clear();
        this.genes.addAll(newGenes);
    }

    public Integer fitness() {
        String t = target;
        int n = genes.size();
        int m = t.length();
        int L = Math.max(n,m);

        int f = Math.abs(m - n);

        for (int i = 0; i < L; i++) {
            if (i >= n || i >= m) {
                f+=1;
            } else {
                char c = genes.get(i);
                char tc = t.charAt(i);
                if (c!= tc) f+=1;
            }
        }
        return f;

        /*
        wagner-fischer algorithm


        String current = this.asString(); // turn ArrayList<Character> to String
        String targetStr = target;        // target

        int n = current.length();
        int m = targetStr.length();

        // 1.create a (n+1) x (m+1) matrix D
        int[][] D = new int[n + 1][m + 1];

        // 2.1 initialize first column
        for (int i = 0; i <= n; i++) {
            D[i][0] = i;
        }
        // 2.2 initialize first row
        for (int j = 0; j <= m; j++) {
            D[0][j] = j;
        }

        // 3.
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (current.charAt(i - 1) == targetStr.charAt(j - 1)) {
                    // if the same char
                    D[i][j] = D[i - 1][j - 1];
                } else {
                    // if not the same char，get the minimum and + 1
                    int deletion = D[i - 1][j] + 1;
                    int insertion = D[i][j - 1] + 1;
                    int substitution = D[i - 1][j - 1] + 1;
                    D[i][j] = Math.min(Math.min(deletion, insertion), substitution);
                }
            }
        }

        // 4.
        return D[n][m] + (Math.abs(n - m) + 1) / 2;

         */
    }

    private static char randomChar() {
        return ALPHABET[RNG.nextInt(ALPHABET.length)];
    }
    private String asString() {
        StringBuilder sb = new StringBuilder(genes.size());
        for (char c : genes) sb.append(c);
        return sb.toString();
    }
    @Override
    public String toString() {
        return "\"" + asString() + "\", " + fitness();
    }
}
