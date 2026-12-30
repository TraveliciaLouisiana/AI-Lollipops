package operator.mutation;

import chromosome.Chromosome;
import java.util.Random;

public interface MutationOperator {
    //pm adalah peluang per gen. 
    void mutate(Chromosome child, double pm, Random random);
}
