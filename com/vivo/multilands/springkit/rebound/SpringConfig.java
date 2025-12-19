package com.vivo.multilands.springkit.rebound;

import com.vivo.multilands.springkit.utils.converter.AfterEffectValueConversion;
import com.vivo.multilands.springkit.utils.converter.BouncyConversion;
import com.vivo.multilands.springkit.utils.converter.GoogleValueConversion;
import com.vivo.multilands.springkit.utils.converter.OrigamiValueConverter;
import com.vivo.multilands.springkit.utils.converter.ReboundValueConversion;

/* loaded from: classes.dex */
public class SpringConfig {
    public static final float AE = 2.0f;
    public static final int FORMULA = 1;
    public static final int REBOUND = 0;
    public static SpringConfig defaultConfig = new SpringConfig(176.0d, 26.0d);
    public double damping;
    public double decay;
    public int flag;
    public double freq;
    public double friction;
    public double stiffness;
    public double tension;

    public SpringConfig(double tension, double friction) {
        this.flag = 0;
        this.tension = tension;
        this.friction = friction;
        this.flag = 0;
    }

    public SpringConfig(double stiffness, double damping, int flag) {
        this.flag = 0;
        this.stiffness = stiffness;
        this.damping = damping;
        this.flag = 1;
    }

    public SpringConfig(double freq, double decay, float flag) {
        this.flag = 0;
        this.freq = freq;
        this.decay = decay;
        this.flag = 2;
    }

    public String toString() {
        StringBuilder s = new StringBuilder();
        s.append("tension,friction=").append("[").append(this.tension).append(",").append(this.friction).append("]").append("stiffness,damping=").append("[").append(this.stiffness).append(",").append(this.damping).append("]");
        return s.toString();
    }

    public static SpringConfig fromOrigamiTensionAndFriction(double qcTension, double qcFriction) {
        return new SpringConfig(OrigamiValueConverter.tensionFromOrigamiValue(qcTension), OrigamiValueConverter.frictionFromOrigamiValue(qcFriction));
    }

    public static SpringConfig fromBouncinessAndSpeed(double bounciness, double speed) {
        BouncyConversion bouncyConversion = new BouncyConversion(speed, bounciness);
        return fromOrigamiTensionAndFriction(bouncyConversion.getBouncyTension(), bouncyConversion.getBouncyFriction());
    }

    public static SpringConfig fromGoogleDampingRatioAndStiffness(double dampingRatio, double stiffness) {
        SpringConfig springConfig = new SpringConfig(stiffness, dampingRatio, 1);
        springConfig.decay = AfterEffectValueConversion.decayFromGoogle(springConfig.stiffness, springConfig.damping);
        springConfig.freq = AfterEffectValueConversion.freqFromGoogle(springConfig.stiffness, springConfig.decay);
        springConfig.tension = ReboundValueConversion.tensionFromStiffness(springConfig.stiffness);
        springConfig.friction = ReboundValueConversion.frictionFromDampingRatio(springConfig.damping, springConfig.stiffness);
        return springConfig;
    }

    public static SpringConfig fromAfterEffectFreqAndDecay(double freq, double decay) {
        SpringConfig springConfig = new SpringConfig(freq, decay, 1.0f);
        springConfig.stiffness = GoogleValueConversion.stiffnessFromAfterEffect(freq, decay);
        springConfig.damping = GoogleValueConversion.dampingRatioFromAfterEffect(decay);
        springConfig.tension = ReboundValueConversion.tensionFromStiffness(springConfig.stiffness);
        springConfig.friction = ReboundValueConversion.frictionFromDampingRatio(springConfig.damping, springConfig.stiffness);
        return springConfig;
    }

    public static SpringConfig fromReboundTensionAndFriction(double tension, double friction) {
        SpringConfig springConfig = new SpringConfig(tension, friction);
        springConfig.stiffness = GoogleValueConversion.stiffnessFromRebound(tension);
        springConfig.damping = GoogleValueConversion.dampingRatioFromRebound(tension, friction);
        springConfig.decay = AfterEffectValueConversion.decayFromGoogle(springConfig.stiffness, springConfig.damping);
        springConfig.freq = AfterEffectValueConversion.freqFromGoogle(springConfig.stiffness, springConfig.decay);
        return springConfig;
    }
}
