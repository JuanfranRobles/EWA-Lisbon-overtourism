package ugr.research.test;

import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;

import ec.util.MersenneTwisterFast;
import ugr.research.model.Model.PropertyUse;
import ugr.research.util.Functions;

public class Test {

    public static void main(String[] args) {
        IntArrayList list = new IntArrayList();
        list.add(1);
        list.add(2);
        list.add(3);
        System.out.println(list.get(0));
        float value = (float) 2 / 3;
        System.out.println(value);
        float val2 = (float) (1.0/0.5);
        System.out.println(val2);
        double val5 = 50.0;
        double stdev = 25.0;
        MersenneTwisterFast random = new MersenneTwisterFast(12324);
        for (int r = 0; r < 10; r++) {
            System.out.println("Random val: " + (random.nextGaussian() * stdev + val5));
            System.out.println("Random value functions: " + (Functions.nextGaussian(random) * stdev + val5));
        }

        double media = 500.0;
        double desviacionEstandar = 3.0;

        // Genera un número gaussiano y aplica la fórmula
        double valorAleatorio = random.nextGaussian() * desviacionEstandar + media;

        // Imprime el resultado
        System.out.println("Valor aleatorio gaussiano: " + valorAleatorio);

        System.out.println("Property Value " + PropertyUse.valueOf("LT"));

        System.out.println("Exp: " + Math.exp((0.0f)));
    }
}
