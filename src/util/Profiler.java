package util ;

public class Profiler {
    // call with
    // Profiler.profile(() -> {method ;}) ;
    public static void profile(String taskName, Runnable task) {
        System.out.println("Profiling " + taskName);

        Runtime runtime = Runtime.getRuntime() ;
        long start = System.nanoTime() ;
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory() ;

        task.run();

        long end = System.nanoTime() ;
        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();

        long duration = end - start;
        long memoryUsed = memoryAfter - memoryBefore ;

        System.out.println("Duration : " + duration / 1000000 + " ms");
        System.out.println("Used memory : " + memoryUsed / 1024 + " Ko");
    }

    // call with
    // Profiler.profile(taskName, () -> {method ;}, iterations) ;
    public static void profile(String taskName, Runnable task, int iterations) {
        System.out.println("Profiling : " + taskName);
        
        Runtime runtime = Runtime.getRuntime();
        long totalDuration = 0;
        long totalMemoryUsed = 0;

        for (int i = 0; i < iterations; i++) {
            runtime.gc(); // Garbage Collector empties the memory

            long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
            long start = System.nanoTime();

            task.run();

            long end = System.nanoTime();
            long memoryAfter = runtime.totalMemory() - runtime.freeMemory();

            totalDuration += (end - start);
            totalMemoryUsed += (memoryAfter - memoryBefore);
        }

        long avgDuration = (totalDuration / iterations);
        long avgMemoryUsed = (totalMemoryUsed / iterations);

        System.out.println("Average duration : " + avgDuration / 1000000 + " ms");
        System.out.println("Average used memory : " + avgMemoryUsed / 1024 + " KB");
    }
}