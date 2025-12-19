package android.view.animation;

import android.util.FloatMath;

/* loaded from: classes.dex */
public class TweenerInterpolator implements Interpolator {
    private TweenerType mTweenerType;

    public enum TweenerType {
        easeInQuad,
        easeOutQuad,
        easeInOutQuad,
        easeInCubic,
        easeOutCubic,
        easeInOutCubic,
        easeInQuart,
        easeOutQuart,
        easeInOutQuart,
        easeInQuint,
        easeOutQuint,
        easeInOutQuint,
        easeInSine,
        easeOutSine,
        easeInOutSine,
        easeInExpo,
        easeOutExpo,
        easeInOutExpo,
        easeInCirc,
        easeOutCirc,
        easeInOutCirc,
        easeInBack,
        easeOutBack,
        easeInOutBack,
        bounce,
        bouncePast,
        easeOutBounce,
        easeFromTo,
        easeFrom,
        easeTo,
        swingFromTo,
        swingFrom,
        swingTo,
        elastic,
        sinusoidal,
        reverse,
        flicker,
        wobble,
        spring
    }

    public TweenerInterpolator(TweenerType type) {
        this.mTweenerType = null;
        this.mTweenerType = type;
    }

    @Override // android.animation.TimeInterpolator
    public float getInterpolation(float input) {
        switch (this.mTweenerType) {
            case easeInQuad:
                return easeInQuad(input);
            case easeOutQuad:
                return easeOutQuad(input);
            case easeInOutQuad:
                return easeInOutQuad(input);
            case easeInCubic:
                return easeInCubic(input);
            case easeOutCubic:
                return easeOutCubic(input);
            case easeInOutCubic:
                easeInOutCubic(input);
                break;
            case easeInQuart:
                break;
            case easeOutQuart:
                return easeOutQuart(input);
            case easeInOutQuart:
                return easeInOutQuart(input);
            case easeInQuint:
                return easeInQuint(input);
            case easeOutQuint:
                return easeOutQuint(input);
            case easeInOutQuint:
                return easeInOutQuint(input);
            case easeInSine:
                return easeInSine(input);
            case easeOutSine:
                return easeOutSine(input);
            case easeInOutSine:
                return easeInOutSine(input);
            case easeInExpo:
                return easeInExpo(input);
            case easeOutExpo:
                return easeOutExpo(input);
            case easeInOutExpo:
                return easeInOutExpo(input);
            case easeInCirc:
                return easeInCirc(input);
            case easeOutCirc:
                return easeOutCirc(input);
            case easeInOutCirc:
                return easeInOutCirc(input);
            case easeInBack:
                return easeInBack(input);
            case easeOutBack:
                return easeOutBack(input);
            case easeInOutBack:
                return easeInOutBack(input);
            case bounce:
                return bounce(input);
            case bouncePast:
                return bouncePast(input);
            case easeOutBounce:
                return easeOutBounce(input);
            case easeFromTo:
                return easeFromTo(input);
            case easeFrom:
                return easeFrom(input);
            case easeTo:
                return easeTo(input);
            case swingFromTo:
                return swingFromTo(input);
            case swingFrom:
                return swingFrom(input);
            case swingTo:
                return swingTo(input);
            case elastic:
                return elastic(input);
            case sinusoidal:
                return sinusoidal(input);
            case reverse:
                return reverse(input);
            case flicker:
                return flicker(input);
            case wobble:
                return wobble(input);
            case spring:
                return spring(input);
            default:
                return linear(input);
        }
        return easeInQuart(input);
    }

    private float easeInQuad(float input) {
        return (float) Math.pow(input, 2.0d);
    }

    private float easeOutQuad(float input) {
        return (float) (-(Math.pow(input - 1.0f, 2.0d) - 1.0d));
    }

    private float easeInOutQuad(float input) {
        float input2 = input / 0.5f;
        if (input2 < 1.0f) {
            return (float) (Math.pow(input2, 2.0d) * 0.5d);
        }
        float input3 = input2 - 2.0f;
        return ((input3 * input3) - 2.0f) * (-0.5f);
    }

    private float easeInCubic(float input) {
        return (float) Math.pow(input, 3.0d);
    }

    private float easeOutCubic(float input) {
        return (float) (Math.pow(input - 1.0f, 3.0d) + 1.0d);
    }

    private float easeInOutCubic(float input) {
        float input2 = input / 0.5f;
        if (input2 < 1.0f) {
            return (float) (Math.pow(input2, 3.0d) * 0.5d);
        }
        return (float) ((Math.pow(input2 - 2.0f, 3.0d) + 2.0d) * 0.5d);
    }

    private float easeInQuart(float input) {
        return (float) Math.pow(input, 4.0d);
    }

    private float easeOutQuart(float input) {
        return (float) (-(Math.pow(input - 1.0f, 4.0d) - 1.0d));
    }

    private float easeInOutQuart(float input) {
        float input2 = (float) (input / 0.5d);
        if (input2 < 1.0f) {
            return (float) (Math.pow(input2, 4.0d) * 0.5d);
        }
        float input3 = input2 - 2.0f;
        return (float) (((input3 * Math.pow(input3, 3.0d)) - 2.0d) * (-0.5d));
    }

    private float easeInQuint(float input) {
        return (float) Math.pow(input, 5.0d);
    }

    private float easeOutQuint(float input) {
        return (float) (Math.pow(input - 1.0f, 5.0d) + 1.0d);
    }

    private float easeInOutQuint(float input) {
        float input2 = input / 0.5f;
        if (input2 < 1.0f) {
            return (float) (Math.pow(input2, 5.0d) * 0.5d);
        }
        return (float) ((Math.pow(input2 - 2.0f, 5.0d) + 2.0d) * 0.5d);
    }

    private float easeInSine(float input) {
        return (-FloatMath.cos((float) (input * 1.5707963267948966d))) + 1.0f;
    }

    private float easeOutSine(float input) {
        return FloatMath.sin((float) (input * 1.5707963267948966d));
    }

    private float easeInOutSine(float input) {
        return (float) ((Math.cos(input * 3.141592653589793d) - 1.0d) * (-0.5d));
    }

    private float easeInExpo(float input) {
        return (float) (input == 0.0f ? 0.0d : Math.pow(2.0d, (input - 1.0f) * 10.0f));
    }

    private float easeOutExpo(float input) {
        return (float) (input != 1.0f ? 1.0d + (-Math.pow(2.0d, (-10.0f) * input)) : 1.0d);
    }

    private float easeInOutExpo(float input) {
        if (input == 0.0f) {
            return 0.0f;
        }
        if (input == 1.0f) {
            return 1.0f;
        }
        if (input / 0.5f < 1.0f) {
            return (float) (Math.pow(2.0d, (r1 - 1.0f) * 10.0f) * 0.5d);
        }
        return (float) (((-Math.pow(2.0d, (r1 - 1.0f) * (-10.0f))) + 2.0d) * 0.5d);
    }

    private float easeInCirc(float input) {
        return -(FloatMath.sqrt(1.0f - (input * input)) - 1.0f);
    }

    private float easeOutCirc(float input) {
        return FloatMath.sqrt((float) (1.0d - Math.pow(input - 1.0f, 2.0d)));
    }

    private float easeInOutCirc(float input) {
        float input2 = input / 0.5f;
        if (input2 < 1.0f) {
            return (FloatMath.sqrt(1.0f - (input2 * input2)) - 1.0f) * (-0.5f);
        }
        float input3 = input2 - 2.0f;
        return (FloatMath.sqrt(1.0f - (input3 * input3)) + 1.0f) * 0.5f;
    }

    private float easeInBack(float input) {
        return input * input * ((2.70158f * input) - 1.70158f);
    }

    private float easeOutBack(float input) {
        float input2 = input - 1.0f;
        return (input2 * input2 * ((2.70158f * input2) + 1.70158f)) + 1.0f;
    }

    private float easeInOutBack(float input) {
        float input2 = input / 0.5f;
        if (input2 < 1.0f) {
            float s = 1.525f * 1.70158f;
            return input2 * input2 * (((s + 1.0f) * input2) - s) * 0.5f;
        }
        float input3 = input2 - 2.0f;
        float s2 = 1.525f * 1.70158f;
        return ((input3 * input3 * (((s2 + 1.0f) * input3) + s2)) + 2.0f) * 0.5f;
    }

    private float bounce(float input) {
        if (input < 0.36363637f) {
            return 7.5625f * input * input;
        }
        if (input < 0.72727275f) {
            float input2 = (float) (input - 0.5454545454545454d);
            return (input2 * 7.5625f * input2) + 0.75f;
        }
        if (input < 0.9090909090909091d) {
            float input3 = (float) (input - 0.8181818181818182d);
            return (input3 * 7.5625f * input3) + 0.9375f;
        }
        float input4 = (float) (input - 0.9545454545454546d);
        return (input4 * 7.5625f * input4) + 0.984375f;
    }

    private float bouncePast(float input) {
        if (input < 0.36363637f) {
            return 7.5625f * input * input;
        }
        if (input < 0.72727275f) {
            float input2 = (float) (input - 0.5454545454545454d);
            return 2.0f - (((input2 * 7.5625f) * input2) + 0.75f);
        }
        if (input < 0.9090909090909091d) {
            float input3 = (float) (input - 0.8181818181818182d);
            return 2.0f - (((input3 * 7.5625f) * input3) + 0.9375f);
        }
        float input4 = (float) (input - 0.9545454545454546d);
        return 2.0f - (((input4 * 7.5625f) * input4) + 0.984375f);
    }

    private float easeOutBounce(float input) {
        if (input < 0.36363636363636365d) {
            return 7.5625f * input * input;
        }
        if (input < 0.72727275f) {
            float input2 = input - 0.54545456f;
            return (input2 * 7.5625f * input2) + 0.75f;
        }
        if (input < 0.9090909090909091d) {
            float input3 = input - 0.8181818f;
            return (input3 * 7.5625f * input3) + 0.9375f;
        }
        float input4 = input - 0.95454544f;
        return (input4 * 7.5625f * input4) + 0.984375f;
    }

    private float easeFromTo(float input) {
        float input2 = input / 0.5f;
        if (input2 < 1.0f) {
            return (float) (Math.pow(input2, 4.0d) * 0.5d);
        }
        float input3 = input2 - 2.0f;
        return (float) (((input3 * Math.pow(input3, 3.0d)) - 2.0d) * (-0.5d));
    }

    private float easeFrom(float input) {
        return (float) Math.pow(input, 4.0d);
    }

    private float easeTo(float input) {
        return (float) Math.pow(input, 0.25d);
    }

    private float swingFromTo(float input) {
        float input2 = input / 0.5f;
        if (input2 < 1.0f) {
            float s = 1.525f * 1.70158f;
            return input2 * input2 * (((s + 1.0f) * input2) - s) * 0.5f;
        }
        float input3 = input2 - 2.0f;
        float s2 = 1.525f * 1.70158f;
        return ((input3 * input3 * (((s2 + 1.0f) * input3) + s2)) + 2.0f) * 0.5f;
    }

    private float swingFrom(float input) {
        return input * input * ((2.70158f * input) - 1.70158f);
    }

    private float swingTo(float input) {
        float input2 = input - 1.0f;
        return (input2 * input2 * ((2.70158f * input2) + 1.70158f)) + 1.0f;
    }

    private float elastic(float input) {
        return (float) ((Math.pow(4.0d, (-8.0f) * input) * (-1.0d) * Math.sin((((6.0f * input) - 1.0f) * 6.283185307179586d) / 2.0d)) + 1.0d);
    }

    private float sinusoidal(float input) {
        return (float) (((-Math.cos(input * 3.141592653589793d)) / 2.0d) + 0.5d);
    }

    private float reverse(float input) {
        return 1.0f - input;
    }

    private float flicker(float input) {
        float input2 = (float) (input + ((Math.random() - 0.5d) / 5.0d));
        float f = 0.0f;
        if (input2 >= 0.0f) {
            f = 1.0f;
            if (input2 <= 1.0f) {
                f = input2;
            }
        }
        return sinusoidal(f);
    }

    private float wobble(float input) {
        return (float) (((-Math.cos((input * 3.141592653589793d) * (9.0f * input))) / 2.0d) + 0.5d);
    }

    private float spring(float input) {
        return (float) (1.0d - (Math.cos((4.5f * input) * 3.141592653589793d) * Math.exp((-input) * 6.0f)));
    }

    private float linear(float input) {
        return input;
    }
}
