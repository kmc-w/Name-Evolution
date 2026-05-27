/**
 * Author: Jonathan Vu, Harman Sandhu, MINGCHUN KAO
 */
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;


public class Population {
    private static final Random RNG = new Random();

    private ArrayList<Genome> genomes;
    public Genome mostFit;
    private final int populationSize;
    private final double mutationRate;

    /**
     * Constructor: Initialize population with numGenomes default genomes
     * @param numGenomes number of genomes to create
     * @param mutationRate mutation rate for each genome
     */
    public Population(Integer numGenomes, Double mutationRate) {
        this.populationSize = numGenomes;
        this.mutationRate = mutationRate;
        this.genomes = new ArrayList<>(numGenomes);

        // Create numGenomes default genomes (each starts as "A")
        for (int i = 0; i < numGenomes; i++) {
            genomes.add(new Genome(mutationRate));
        }

        updateMostFit();
    }

    /**
     * Execute one breeding cycle:
     * - Update mostFit
     * - Delete least-fit half
     * - Repopulate via cloning/mutation or crossover/mutation
     */
    public void day() {


        // This Sorts by fitness (ascending - best first)
        genomes.sort(Comparator.comparingInt(Genome::fitness));

        // Keeps only the most-fit half
        int halfSize = genomes.size() / 2;

        ArrayList<Genome> survivors = new ArrayList<>();
        for (int i = 0; i < halfSize; i++) {
            survivors.add(genomes.get(i));
        }

        // Repopulate to orginal size
        int numToCreate = populationSize - halfSize;
        for (int i = 0; i < numToCreate; i++) {
            if (RNG.nextBoolean()) {
                // Clones and mutates
                int randomIndex = RNG.nextInt(halfSize);
                Genome orginal = survivors.get(randomIndex);
                Genome clone = new Genome(orginal);
                clone.mutate();
                survivors.add(clone);
            } else {
                // Clones, crossover, and mutates
                int randomIndex1 = RNG.nextInt(halfSize);
                Genome orginal = survivors.get(randomIndex1);
                Genome clone = new Genome(orginal);

                int randomIndex2 = RNG.nextInt(halfSize);
                Genome other = survivors.get(randomIndex2);
                clone.crossover(other);

                clone.mutate();
                survivors.add(clone);
            }
        }
        genomes = survivors;
        updateMostFit();
    }

    /**
     * Updates mostFit to the genome with the lowest Fitness
     */
    private void updateMostFit(){
        mostFit = genomes.get(0);
        for (int i = 0; i < genomes.size(); i++) {
            Genome g = genomes.get(i);
            if (g.fitness() < mostFit.fitness()) {
                mostFit = g;
            }
        }
    }

    /**
     * Display all genomes in the population
     */
    public void displayPopulation(){
        for (int i = 0; i < genomes.size(); i++){
            System.out.println("Genome " + i + ": " + genomes.get(i));
        }
    }
    /**
     * Get the most-fit genome in the population
     * @return the genome with the lowest fitness
     */
    public Genome getMostFit(){
        return mostFit;
    }
}