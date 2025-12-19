package vivo.app.backup.utils;

import android.util.Log;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes.dex */
public class ThreadPoolUtils {
    private static final String TAG = "ThreadPoolUtils";

    public static ThreadPoolExecutor makeHeavyTaskThreadPool(String name) {
        int availableProcessors = Runtime.getRuntime().availableProcessors();
        return makeThreadPool(name, availableProcessors * 2, availableProcessors * 2, getDefaultWorkQueue());
    }

    public static ThreadPoolExecutor makeSingleThreadPool(String name) {
        return makeThreadPool(name, 1, 1, getDefaultWorkQueue());
    }

    public static ThreadPoolExecutor makeSingleThreadPoolNoKeepIfIdle(String name) {
        return makeThreadPool(name, 0, 1, getDefaultWorkQueue());
    }

    public static ThreadPoolExecutor makeThreadPool(String name, int coreSize, int maxSize, BlockingQueue<Runnable> workQueue) {
        return new ThreadPool(name, coreSize, maxSize, 60L, TimeUnit.SECONDS, workQueue, defaultThreadFactory(name), getDiscardPolicy());
    }

    private static BlockingQueue<Runnable> getDefaultWorkQueue() {
        return new LinkedBlockingQueue();
    }

    public static RejectedExecutionHandler getDiscardPolicy() {
        return new DiscardPolicy();
    }

    private static class DiscardPolicy implements RejectedExecutionHandler {
        @Override // java.util.concurrent.RejectedExecutionHandler
        public void rejectedExecution(Runnable r, ThreadPoolExecutor e) {
            Log.w(ThreadPoolUtils.TAG, "rejectedExecution: " + (e != null ? e.toString() : null));
        }
    }

    public static ThreadFactory defaultThreadFactory(String name) {
        return new DefaultThreadFactory(name);
    }

    private static class DefaultThreadFactory implements ThreadFactory {
        private static final AtomicInteger poolNumber = new AtomicInteger(1);
        private final ThreadGroup group;
        private final String name;
        private final String namePrefix;
        private final AtomicInteger threadNumber = new AtomicInteger(1);

        DefaultThreadFactory(String name) {
            SecurityManager s = System.getSecurityManager();
            this.name = name != null ? name : ThreadPoolUtils.TAG;
            this.group = s != null ? s.getThreadGroup() : Thread.currentThread().getThreadGroup();
            this.namePrefix = name + "-" + poolNumber.getAndIncrement() + "-thread-";
        }

        @Override // java.util.concurrent.ThreadFactory
        public Thread newThread(Runnable r) {
            Thread t = new Thread(this.group, r, this.namePrefix + this.threadNumber.getAndIncrement(), 0L);
            if (t.isDaemon()) {
                t.setDaemon(false);
            }
            if (t.getPriority() != 5) {
                t.setPriority(5);
            }
            return t;
        }
    }

    private static class ThreadPool extends ThreadPoolExecutor {
        private final String name;

        public ThreadPool(String name, int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue, ThreadFactory threadFactory, RejectedExecutionHandler handler) {
            super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, handler);
            this.name = name;
        }

        @Override // java.util.concurrent.ThreadPoolExecutor
        public String toString() {
            return "ThreadPool{name='" + this.name + "'} and super is " + super.toString();
        }
    }
}
