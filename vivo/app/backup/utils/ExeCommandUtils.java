package vivo.app.backup.utils;

import android.util.Log;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/* loaded from: classes.dex */
public class ExeCommandUtils {
    private static final String TAG = "ExeCommandUtils";
    private boolean bRunning;
    private boolean bSynchronous;
    private BufferedReader errorResult;
    ReadWriteLock lock;
    private DataOutputStream os;
    private Process process;
    private StringBuffer result;
    private BufferedReader successResult;
    private final ThreadPoolExecutor threadPoolExecutor;

    public ExeCommandUtils(boolean synchronous) {
        this.bRunning = false;
        this.lock = new ReentrantReadWriteLock();
        this.result = new StringBuffer();
        this.threadPoolExecutor = ThreadPoolUtils.makeHeavyTaskThreadPool(TAG);
        this.bSynchronous = synchronous;
    }

    public ExeCommandUtils() {
        this.bRunning = false;
        this.lock = new ReentrantReadWriteLock();
        this.result = new StringBuffer();
        this.threadPoolExecutor = ThreadPoolUtils.makeHeavyTaskThreadPool(TAG);
        this.bSynchronous = true;
    }

    public boolean isRunning() {
        return this.bRunning;
    }

    public String getResult() {
        Lock readLock = this.lock.readLock();
        readLock.lock();
        try {
            return new String(this.result);
        } finally {
            readLock.unlock();
        }
    }

    public ExeCommandUtils run(String command, final int maxTime) throws InterruptedException, IOException {
        Log.d(TAG, "run command:" + command + ",maxtime:" + maxTime);
        if (command == null || command.length() == 0) {
            return this;
        }
        try {
            this.process = Runtime.getRuntime().exec("sh");
            this.bRunning = true;
            this.successResult = new BufferedReader(new InputStreamReader(this.process.getInputStream()));
            this.errorResult = new BufferedReader(new InputStreamReader(this.process.getErrorStream()));
            this.os = new DataOutputStream(this.process.getOutputStream());
            final CountDownLatch latch = new CountDownLatch(2);
            try {
                this.os.write(command.getBytes());
                this.os.writeBytes("\n");
                this.os.flush();
                this.os.writeBytes("exit\n");
                this.os.flush();
                this.os.close();
                if (maxTime > 0) {
                    this.threadPoolExecutor.execute(new Runnable() { // from class: vivo.app.backup.utils.ExeCommandUtils.1
                        @Override // java.lang.Runnable
                        public void run() throws InterruptedException {
                            try {
                                Thread.sleep(maxTime);
                            } catch (Exception e) {
                            }
                            try {
                                ExeCommandUtils.this.process.exitValue();
                            } catch (IllegalThreadStateException e2) {
                                Log.e(ExeCommandUtils.TAG, "take maxTime,forced to destroy process");
                                ExeCommandUtils.this.process.destroy();
                            }
                        }
                    });
                }
                this.threadPoolExecutor.execute(new Runnable() { // from class: vivo.app.backup.utils.ExeCommandUtils.2
                    @Override // java.lang.Runnable
                    public void run() throws IOException {
                        Lock writeLock = ExeCommandUtils.this.lock.writeLock();
                        while (true) {
                            try {
                                try {
                                    String line = ExeCommandUtils.this.successResult.readLine();
                                    if (line != null) {
                                        writeLock.lock();
                                        ExeCommandUtils.this.result.append(line + "\n");
                                        writeLock.unlock();
                                    } else {
                                        try {
                                            ExeCommandUtils.this.successResult.close();
                                            latch.countDown();
                                            return;
                                        } catch (Exception e) {
                                            Log.e(ExeCommandUtils.TAG, "close InputStream exception:" + e.toString());
                                            return;
                                        }
                                    }
                                } catch (Exception e2) {
                                    Log.e(ExeCommandUtils.TAG, "read InputStream exception:" + e2.toString());
                                    try {
                                        ExeCommandUtils.this.successResult.close();
                                        latch.countDown();
                                        return;
                                    } catch (Exception e3) {
                                        Log.e(ExeCommandUtils.TAG, "close InputStream exception:" + e3.toString());
                                        return;
                                    }
                                }
                            } catch (Throwable th) {
                                try {
                                    ExeCommandUtils.this.successResult.close();
                                    latch.countDown();
                                } catch (Exception e4) {
                                    Log.e(ExeCommandUtils.TAG, "close InputStream exception:" + e4.toString());
                                }
                                throw th;
                            }
                        }
                    }
                });
                this.threadPoolExecutor.execute(new Runnable() { // from class: vivo.app.backup.utils.ExeCommandUtils.3
                    @Override // java.lang.Runnable
                    public void run() throws IOException {
                        Lock writeLock = ExeCommandUtils.this.lock.writeLock();
                        while (true) {
                            try {
                                try {
                                    String line = ExeCommandUtils.this.errorResult.readLine();
                                    if (line != null) {
                                        writeLock.lock();
                                        ExeCommandUtils.this.result.append(line + "\n");
                                        writeLock.unlock();
                                    } else {
                                        try {
                                            ExeCommandUtils.this.errorResult.close();
                                            latch.countDown();
                                            return;
                                        } catch (Exception e) {
                                            Log.e(ExeCommandUtils.TAG, "read ErrorStream exception:" + e.toString());
                                            return;
                                        }
                                    }
                                } catch (Exception e2) {
                                    Log.e(ExeCommandUtils.TAG, "read ErrorStream exception:" + e2.toString());
                                    try {
                                        ExeCommandUtils.this.errorResult.close();
                                        latch.countDown();
                                        return;
                                    } catch (Exception e3) {
                                        Log.e(ExeCommandUtils.TAG, "read ErrorStream exception:" + e3.toString());
                                        return;
                                    }
                                }
                            } catch (Throwable th) {
                                try {
                                    ExeCommandUtils.this.errorResult.close();
                                    latch.countDown();
                                } catch (Exception e4) {
                                    Log.e(ExeCommandUtils.TAG, "read ErrorStream exception:" + e4.toString());
                                }
                                throw th;
                            }
                        }
                    }
                });
                latch.await();
                try {
                    try {
                        this.process.waitFor();
                        this.bRunning = false;
                    } catch (Exception e) {
                        this.bRunning = false;
                    }
                    Log.d(TAG, "run command process end");
                } catch (Throwable th) {
                    this.bRunning = false;
                    Log.d(TAG, "run command process end");
                    throw th;
                }
            } catch (Exception e2) {
                Log.e(TAG, "run command process exception:" + e2.toString());
            }
            return this;
        } catch (Exception e3) {
            return this;
        }
    }
}
