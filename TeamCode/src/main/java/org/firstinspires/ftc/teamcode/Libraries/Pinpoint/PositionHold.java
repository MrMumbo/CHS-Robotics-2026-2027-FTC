package org.firstinspires.ftc.teamcode.Libraries.Pinpoint;

/**
 * Holds the robot at a remembered spot ("position lock").
 *
 * This class is pure math (no FTC classes) so it is easy to test.
 *
 * COORDINATES (what the Pinpoint reports, after Hardware applies its sign fixes):
 *   x       = inches forward
 *   y       = inches to the LEFT
 *   heading = radians, counterclockwise is positive
 *
 * OUTPUT uses the same convention as Hardware.drive():
 *   outX = strafe (positive = right)
 *   outY = forward (positive = forward)
 *   outR = rotate (positive = clockwise)
 *
 * HOW IT WORKS
 *   1. setAnchor(...)  remembers where we are when lock is pressed.
 *   2. update(...)     runs every loop. It measures the error (how far we are from the
 *      anchor), turns that error into "forward / left / turn" amounts from the ROBOT's point
 *      of view, then makes a motor command from each one:
 *         command = KP * error  +  KD * (how fast the error is changing)
 *      KP is the push: the further away we are, the harder we drive back.
 *      KD is the brake: it slows the push down as we approach so we don't overshoot.
 */
public class PositionHold {

    // ----- tuning (start here if it feels weak, jittery, or wobbly) -----
    public static double KP_POS = 0.08;    // power per inch of error
    public static double KD_POS = 0.009;   // damping: power per (inch/second)
    public static double KP_HEAD = 1.5;    // power per radian of heading error
    public static double KD_HEAD = 0.10;   // damping for heading
    public static double MAX_POWER = 0.5;  // no wheel will ever be asked for more than this
    public static double POS_DEADBAND_IN = 0.5;                    // closer than this = stop pushing
    public static double HEAD_DEADBAND_RAD = Math.toRadians(1.0);  // same for heading

    private static final double OLD_DERIV_WEIGHT = 0.6; // smooths the "how fast" number
    private static final double MIN_DT = 1e-4;          // ignore loops faster than this
    private static final double MAX_DT = 0.1;           // after a pause this long, forget the old sample

    private double anchorX, anchorY, anchorHeading;
    private boolean hasLast = false;
    private double lastFwd, lastLeft, lastHead;
    private double dFwd, dLeft, dHead;

    // results of the latest update() (public so Hardware can use them and show telemetry)
    public double outX, outY, outR;
    public double errForward, errLeft, errHeading;

    /** Remember "here" as the spot to hold. */
    public void setAnchor(double x, double y, double heading) {
        anchorX = x;
        anchorY = y;
        anchorHeading = heading;
        hasLast = false;
        dFwd = dLeft = dHead = 0;
        outX = outY = outR = 0;
        errForward = errLeft = errHeading = 0;
    }

    /** Call once per loop while locked. dt = seconds since the previous call. */
    public void update(double x, double y, double heading, double dt) {
        // 1. Error in the Pinpoint's frame: the vector from where we are to the anchor.
        double ex = anchorX - x;
        double ey = anchorY - y;

        // 2. Turn that vector into the robot's point of view (rotate by our heading).
        //    Forward and left are the robot's own axes written in Pinpoint coordinates.
        double cos = Math.cos(heading);
        double sin = Math.sin(heading);
        errForward = ex * cos + ey * sin;
        errLeft = -ex * sin + ey * cos;
        errHeading = wrap(anchorHeading - heading);

        // 3. How fast is each error changing? (smoothed, so sensor noise doesn't shake the motors)
        if (hasLast && dt >= MIN_DT && dt < MAX_DT) {
            dFwd = OLD_DERIV_WEIGHT * dFwd + (1 - OLD_DERIV_WEIGHT) * ((errForward - lastFwd) / dt);
            dLeft = OLD_DERIV_WEIGHT * dLeft + (1 - OLD_DERIV_WEIGHT) * ((errLeft - lastLeft) / dt);
            dHead = OLD_DERIV_WEIGHT * dHead + (1 - OLD_DERIV_WEIGHT) * ((errHeading - lastHead) / dt);
            lastFwd = errForward;
            lastLeft = errLeft;
            lastHead = errHeading;
        } else if (!hasLast || dt >= MAX_DT) {
            dFwd = dLeft = dHead = 0;
            lastFwd = errForward;
            lastLeft = errLeft;
            lastHead = errHeading;
        }
        hasLast = true;

        // 4. Make the commands. Signs matter here:
        //    target is ahead of us (errForward > 0)  -> drive forward  (outY positive)
        //    target is to our left (errLeft > 0)     -> strafe LEFT    (outX negative, since + is right)
        //    target heading is counterclockwise of us (errHeading > 0) -> turn CCW (outR negative, since + is clockwise)
        boolean closeEnough = Math.hypot(errForward, errLeft) < POS_DEADBAND_IN;
        boolean headingOk = Math.abs(errHeading) < HEAD_DEADBAND_RAD;

        outY = closeEnough ? 0 : KP_POS * errForward + KD_POS * dFwd;
        outX = closeEnough ? 0 : -(KP_POS * errLeft + KD_POS * dLeft);
        outR = headingOk ? 0 : -(KP_HEAD * errHeading + KD_HEAD * dHead);

        // 5. Each wheel gets (+/-x) + (+/-y) + (+/-r), so if |x|+|y|+|r| <= MAX_POWER
        //    then no wheel can exceed MAX_POWER. Scale everything down together if needed.
        double sum = Math.abs(outX) + Math.abs(outY) + Math.abs(outR);
        if (sum > MAX_POWER) {
            double scale = MAX_POWER / sum;
            outX *= scale;
            outY *= scale;
            outR *= scale;
        }
    }

    /** Wrap an angle into -PI..PI so we always turn the short way. */
    private static double wrap(double a) {
        while (a > Math.PI) a -= 2 * Math.PI;
        while (a < -Math.PI) a += 2 * Math.PI;
        return a;
    }
}