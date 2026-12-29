package ga;

import chromosome.Chromosome;

public record Individual(Chromosome chromosome, double fitness) implements Comparable<Individual> {

    @Override
    public int compareTo(Individual other) {
        return Double.compare(other.fitness, fitness);
    }
}
