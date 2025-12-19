package com.vivo.multilands.springkit.rebound;

import android.util.Log;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/* loaded from: classes.dex */
public class BaseSpringSystem {
    private static final String TAG = "BaseSpringSystem";
    private final SpringLooper mSpringLooper;
    private final Map<String, Spring> mSpringRegistry = new ConcurrentHashMap();
    private final Set<Spring> mActiveSprings = new CopyOnWriteArraySet();
    private final CopyOnWriteArraySet<SpringSystemListener> mListeners = new CopyOnWriteArraySet<>();
    private boolean mIdle = true;

    public BaseSpringSystem(SpringLooper springLooper) {
        if (springLooper == null) {
            throw new IllegalArgumentException("springLooper is required");
        }
        this.mSpringLooper = springLooper;
        this.mSpringLooper.setSpringSystem(this);
    }

    public boolean getIsIdle() {
        return this.mIdle;
    }

    public Spring createSpring() {
        Spring spring = new Spring(this);
        registerSpring(spring);
        return spring;
    }

    public Spring getSpringById(String id) {
        if (id == null) {
            throw new IllegalArgumentException("id is required");
        }
        return this.mSpringRegistry.get(id);
    }

    public List<Spring> getAllSprings() {
        List<Spring> list;
        Collection<Spring> collection = this.mSpringRegistry.values();
        if (collection instanceof List) {
            list = (List) collection;
        } else {
            list = new ArrayList<>(collection);
        }
        return Collections.unmodifiableList(list);
    }

    void registerSpring(Spring spring) {
        if (spring == null) {
            throw new IllegalArgumentException("spring is required");
        }
        if (this.mSpringRegistry.containsKey(spring.getId())) {
            throw new IllegalArgumentException("spring is already registered");
        }
        this.mSpringRegistry.put(spring.getId(), spring);
    }

    void deregisterSpring(Spring spring) {
        if (spring == null) {
            throw new IllegalArgumentException("spring is required");
        }
        this.mActiveSprings.remove(spring);
        this.mSpringRegistry.remove(spring.getId());
    }

    void deregisterActive(Spring spring) {
        if (spring == null) {
            throw new IllegalArgumentException("spring is required");
        }
        this.mActiveSprings.remove(spring);
    }

    void advance(double deltaTime) {
        ArrayList<Spring> temp = null;
        for (Spring spring : this.mActiveSprings) {
            if (spring.systemShouldAdvance()) {
                spring.advance(deltaTime / 1000.0d);
            } else {
                if (temp == null) {
                    temp = new ArrayList<>();
                }
                temp.add(spring);
            }
        }
        if (temp != null) {
            Iterator<Spring> it = temp.iterator();
            while (it.hasNext()) {
                Spring s = it.next();
                this.mActiveSprings.remove(s);
            }
        }
    }

    public void loop(double ellapsedMillis) {
        Iterator<SpringSystemListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            SpringSystemListener listener = it.next();
            listener.onBeforeIntegrate(this);
        }
        advance(ellapsedMillis);
        if (this.mActiveSprings.isEmpty() && this.mListeners.isEmpty()) {
            this.mIdle = true;
        }
        Iterator<SpringSystemListener> it2 = this.mListeners.iterator();
        while (it2.hasNext()) {
            SpringSystemListener listener2 = it2.next();
            listener2.onAfterIntegrate(this);
        }
        if (this.mIdle) {
            this.mSpringLooper.stop();
        }
    }

    void activateSpring(String springId) {
        Spring spring = this.mSpringRegistry.get(springId);
        if (spring == null) {
            throw new IllegalArgumentException("springId " + springId + " does not reference a registered spring");
        }
        Log.d(TAG, "springId=" + springId);
        this.mActiveSprings.add(spring);
        if (getIsIdle()) {
            this.mIdle = false;
            this.mSpringLooper.start();
        }
    }

    public void addListener(SpringSystemListener newListener) {
        if (newListener == null) {
            throw new IllegalArgumentException("newListener is required");
        }
        this.mListeners.add(newListener);
    }

    public void removeListener(SpringSystemListener listenerToRemove) {
        if (listenerToRemove == null) {
            throw new IllegalArgumentException("listenerToRemove is required");
        }
        this.mListeners.remove(listenerToRemove);
    }

    public void removeAllListeners() {
        this.mListeners.clear();
    }

    public void activateSpring(SpringSystemListener newListener) {
        addListener(newListener);
        if (getIsIdle()) {
            this.mIdle = false;
            this.mSpringLooper.start();
        }
    }

    public void deregisterSpring(SpringSystemListener newListener) {
        removeListener(newListener);
        Log.d(TAG, "deregisterSpring with newListener, size is " + this.mListeners.size());
    }
}
