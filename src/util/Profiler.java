package util ;

import java.util.function.Supplier;

public class Profiler {
    // call with
    // Profiler.profile(() -> method ) ;
    public static <T> T profile(String name, Supplier<T> task) {
        System.out.println("Profiling " + name);

        Runtime runtime = Runtime.getRuntime() ;
        runtime.gc() ;
        long start = System.nanoTime() ;
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory() ;

        T result = task.get();

        long end = System.nanoTime() ;
        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();

        double duration = end - start;
        double memoryUsed = memoryAfter - memoryBefore ;


        duration = Math.round(duration / 10000);
        duration /= 100 ;

        System.out.println("Average duration : " + duration + " ms");
        System.out.println("Used memory : " + memoryUsed / 1024 + " KB");

        return result ;
    }

    // call with
    // Profiler.profile(taskName, () -> method , iterations) ;
    public static <T> T profile(String name, Supplier<T> task, int iterations) {
        System.out.println("Profiling : " + name);
        
        Runtime runtime = Runtime.getRuntime();
        long totalDuration = 0;
        long totalMemoryUsed = 0;

        for (int i = 0; i < iterations; i++) {
            runtime.gc(); // Garbage Collector empties the memory

            long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
            long start = System.nanoTime();

            task.get();

            long end = System.nanoTime();
            long memoryAfter = runtime.totalMemory() - runtime.freeMemory();

            totalDuration += (end - start);
            totalMemoryUsed += (memoryAfter - memoryBefore);
        }

        double avgDuration = (totalDuration / iterations);
        long avgMemoryUsed = (totalMemoryUsed / iterations);

        avgDuration = Math.round(avgDuration / 10000);
        avgDuration /= 100 ;

        System.out.println("Average duration : " + avgDuration + " ms");
        System.out.println("Average used memory : " + avgMemoryUsed / 1024 + " KB");

        return task.get() ;
    }
}