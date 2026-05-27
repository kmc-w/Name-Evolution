/**
 * Author: Jonathan Vu, Harman Sandhu, MINGCHUN KAO
 */
public class Main {

    public static void main(String[] args) {

        testGenome();
        testPopulation();

        final int POPULATION_SIZE = 100;
        final double MUTATION_RATE = 0.05;

        Population pop = new Population(POPULATION_SIZE, MUTATION_RATE);


        int generation = 0; // must equal number of times day() has been called
        long startTime = System.currentTimeMillis();


        // print initial state (Gen 0) for readability.
        System.out.println("Gen " + generation + ": " + pop.getMostFit());


        // Evolve until the target is reached
        while (pop.getMostFit().fitness() > 0) {


            pop.day(); // one evolutionary cycle
            generation++; // generation count equals number of times day() was called


            // REQUIRED: after each execution of day(), output generation + most-fit genome
            System.out.println("Gen " + generation + ": (" + pop.getMostFit()+")");
        }


        long endTime = System.currentTimeMillis();


        System.out.println("Generations: " + generation);
        System.out.println("Running time: " + (endTime - startTime) + " milliseconds.");
    }

    /**
     * Tests Genome class methods without JUnit.
     * (Mostly property-based because Genome behavior is randomized.)
     */
    public static void testGenome() {
        System.out.println("===== testGenome() =====");


        String oldTarget = Genome.target;


        try {
            // Deterministic test: mutationRate 0 => mutate() should not change "A"
            Genome.target = "A";


            Genome g0 = new Genome(0.0);
            System.out.println("Default genome: " + g0);
            System.out.println("fitness (target='A') should be 0 -> " + g0.fitness());


            String before = genomeString(g0);
            g0.mutate();
            String after = genomeString(g0);
            System.out.println("After mutate() with rate 0, string should be unchanged -> " + g0);
            if (!before.equals(after)) {
                System.out.println("WARNING: mutationRate=0 changed genome unexpectedly.");
            }
            // Copy constructor test
            Genome copy = new Genome(g0);
            System.out.println("Copy constructor clone: " + copy);


            // Crossover test (probabilistic content, but deterministic property: length stays >= 1)
            Genome p1 = new Genome(1.0);
            Genome p2 = new Genome(1.0);
            p1.mutate(); // with rate 1, string length will remain 1 but char will randomize
            p2.mutate();


            String s1 = genomeString(p1);
            String s2 = genomeString(p2);


            System.out.println("Parent1: " + p1);
            System.out.println("Parent2: " + p2);


            p1.crossover(p2);
            String child = genomeString(p1);
            System.out.println("After crossover (stored in Parent1): " + p1);

            if (child.length() < 1) {
                System.out.println("WARNING: crossover produced empty genome string.");
            }
            // If both parents are length 1, child should be exactly one of their chars.
            if (s1.length() == 1 && s2.length() == 1 && child.length() == 1) {
                if (!child.equals(s1) && !child.equals(s2)) {
                    System.out.println("WARNING: crossover child is not from either parent (unexpected for len=1).");
                }
            }


        } finally {
            // Restore original target
            Genome.target = oldTarget;
        }


        System.out.println("========================");
        System.out.println();
    }


    /**
     * Extracts the genome's character string from Genome.toString(),
     * which your class formats like: "SOME STRING" fitness=...
     */
    private static String genomeString(Genome g) {
        String s = g.toString();
        int firstQuote = s.indexOf('"');
        int secondQuote = s.indexOf('"', firstQuote + 1);
        if (firstQuote >= 0 && secondQuote > firstQuote) {
            return s.substring(firstQuote + 1, secondQuote);
        }
        // Fallback (shouldn't happen with your toString)
        return s;
    }

    /**
     * Tests Population class methods without JUnit.
     */
    public static void testPopulation() {
        System.out.println("===== testPopulation() =====");


        String oldTarget = Genome.target;


        try {
            // Make target easy so fitness can be 0 immediately (deterministic sanity check)
            Genome.target = "A";


            Population p = new Population(10, 0.0);
            System.out.println("Initial mostFit: " + p.getMostFit());
            System.out.println("Display population:");
            p.displayPopulation();


            // day() should not crash; with mutationRate 0, everything stays "A"
            p.day();
            System.out.println("After one day(), mostFit: " + p.getMostFit());

            // Another quick run with mutation
            Genome.target = "AB";
            Population p2 = new Population(10, 0.5);
            System.out.println("Initial mostFit (target='AB'): " + p2.getMostFit());
            p2.day();
            System.out.println("After one day() (target='AB'): " + p2.getMostFit());


        } finally {
            Genome.target = oldTarget;//Professor's name
        }


        System.out.println("===========================");
        System.out.println();
    }
}