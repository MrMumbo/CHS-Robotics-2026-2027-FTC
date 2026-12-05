package org.firstinspires.ftc.teamcode.Merriman.Hardware;

import static com.qualcomm.robotcore.hardware.DcMotor.RunMode.RUN_USING_ENCODER;
import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;
import static com.qualcomm.robotcore.hardware.DcMotorSimple.Direction.REVERSE;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Libraries.Pinpoint.PositionHold;
import org.firstinspires.ftc.teamcode.Libraries.Vision.LimeLight;

public class Hardware {

    // Indexer servo positions (0.3 while the flipper key is held / feeding, 0.6 otherwise)
    public static final double INDEXER_LIFT = 0.3;
    public static final double INDEXER_REST = 0.6;

    // Defender: press B and it runs UP (negative power) for DEFENDER_MOVE_SECONDS, then stops
    // and sits at 0 power. Press B again to lower it. No calibration needed.
    // TUNE: if it stops short of the top, raise DEFENDER_MOVE_SECONDS. If it grinds against the
    // top for a while, lower it.
    public static final double DEFENDER_RAISE_POWER = 0.6;
    public static final double DEFENDER_LOWER_POWER = 0.4;
    public static final double DEFENDER_MOVE_SECONDS = 1.0;
    private static final int DEFENDER_DEADBAND = 40; // encoder ticks of sag before it pushes back up

    // Pinpoint sign fixes. With the robot on the floor, push it by hand and watch the pose
    // telemetry: forward should make X go UP, pushing left should make Y go UP, and turning
    // counterclockwise should make Heading go UP. If one goes the wrong way, change that
    // constant to -1 (these only affect the position lock, not the telemetry numbers).
    private static final double POSE_X_SIGN = 1;
    private static final double POSE_Y_SIGN = 1;
    private static final double POSE_HEADING_SIGN = 1;

    ElapsedTime Movetimer = new ElapsedTime();
    public DcMotor frontRight;
    public DcMotor frontLeft;
    public DcMotor backRight;
    public DcMotor backLeft;
    public DcMotorEx intake;
    public DcMotorEx flyWheel;
    public DcMotor defender;
    public Servo indexer;
    public LimeLight limeLight = new LimeLight();
    public IMU imu;
    public GoBildaPinpointDriver pinpoint;

    private boolean lockEnable = false;
    private final PositionHold hold = new PositionHold();
    private final ElapsedTime holdTimer = new ElapsedTime();

    private enum DefenderState { DOWN, RAISING, UP, LOWERING }
    private DefenderState defenderState = DefenderState.DOWN;
    private final ElapsedTime defenderTimer = new ElapsedTime();
    private int defenderStartPos;  // encoder position when the raise began
    private int defenderUpPos;     // encoder position where it ended up (this becomes "up")
    private int defenderUpSign;    // which way the encoder counts going up: +1, -1, or 0 (never saw it move)

    public void declareHardware(HardwareMap hwMap) {
        limeLight.initLL(hwMap);

        frontRight = hwMap.get(DcMotor.class, "frontRight");
        frontLeft = hwMap.get(DcMotor.class, "frontLeft");
        backRight = hwMap.get(DcMotor.class, "backRight");
        backLeft = hwMap.get(DcMotor.class, "backLeft");
        indexer = hwMap.get(Servo.class, "indexer");
        intake = hwMap.get(DcMotorEx.class, "intake");
        flyWheel = hwMap.get(DcMotorEx.class, "flyWheel");
        defender = hwMap.get(DcMotor.class, "defender");
        pinpoint = hwMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.setOffsets(3, 0, DistanceUnit.INCH);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD
        );
        // Zeroes the position and measures the Pinpoint's gyro zero point (takes about 0.25 s).
        // The robot must be completely still during init for the heading to stay steady.
        pinpoint.resetPosAndIMU();
        flyWheel.setZeroPowerBehavior(BRAKE);
        flyWheel.setMode(RUN_USING_ENCODER);
        backRight.setDirection(REVERSE);

        frontRight.setZeroPowerBehavior(BRAKE);
        frontLeft.setZeroPowerBehavior(BRAKE);
        backRight.setZeroPowerBehavior(BRAKE);
        backLeft.setZeroPowerBehavior(BRAKE);

        defender.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        defender.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        defender.setZeroPowerBehavior(BRAKE);

        imu = hwMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                RevHubOrientationOnRobot.LogoFacingDirection.UP;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD;

        RevHubOrientationOnRobot orientationOnRobot = new
                RevHubOrientationOnRobot(logoDirection, usbDirection);
        imu.initialize(new IMU.Parameters(orientationOnRobot));
    }

    // ---------------------------------------------------------------- driving

    // The one place the mecanum mix lives, so teleop, LL aim, position hold and auto can't
    // drift apart. x = strafe (+ right), y = forward (+ forward), r = rotate (+ clockwise)
    private void setDrivePowers(double x, double y, double r) {
        frontRight.setPower(-x + y - r);
        frontLeft.setPower(-x - y - r);
        backRight.setPower(x + y - r);
        backLeft.setPower(-x + y + r);
    }

    private void stopDrive() {
        setDrivePowers(0, 0, 0);
    }

    public void drive(float x, float y, float r) {
        if (lockEnable) {
            holdPosition(); // locked: ignore the sticks and drive back to the remembered spot
            return;
        }
        setDrivePowers(x, y, r);
    }

    public void driveLL(float x, float y, float r, int primeTagID) {
        if (lockEnable) {
            holdPosition();
            return;
        }
        LLResultTypes.FiducialResult tag = limeLight.getTag(primeTagID);
        double turn = (tag != null) ? tag.getTargetXDegrees() / 40.0 : r;
        setDrivePowers(x, y, turn);
    }

    public void driveTime(LinearOpMode opMode, float x, float y, float r, float time) {
        Movetimer.reset();
        while (opMode.opModeIsActive() && Movetimer.seconds() < time) {
            setDrivePowers(x, y, r);
        }
        stopDrive();
    }

    public void driveFieldRel(float x, float y, float r) {
        float robotHeading = (float) imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        float rotX = (float) (x * Math.cos(-robotHeading) - y * Math.sin(-robotHeading));
        float rotY = (float) (x * Math.sin(-robotHeading) + y * Math.cos(-robotHeading));

        drive(rotX, -rotY, r);
    }

    // ---------------------------------------------------------------- pinpoint / position lock

    // Ask the Pinpoint for fresh data. Must run once at the top of every loop; getPosition()
    // only returns what the last update() fetched.
    public void updatePinpoint() {
        pinpoint.update();
    }

    // Y button. Turning lock ON remembers the robot's current spot as "0,0". While locked,
    // drive() / driveLL() drive back to that spot every loop. Turning it OFF returns control
    // to the sticks.
    public void toggleLock(boolean toggle) {
        if (!toggle) return;

        lockEnable = !lockEnable;
        if (lockEnable) {
            Pose2D pose = pinpoint.getPosition();
            hold.setAnchor(
                    POSE_X_SIGN * pose.getX(DistanceUnit.INCH),
                    POSE_Y_SIGN * pose.getY(DistanceUnit.INCH),
                    POSE_HEADING_SIGN * pose.getHeading(AngleUnit.RADIANS));
            holdTimer.reset();
        } else {
            stopDrive();
        }
    }

    // Runs once per loop while locked (from drive/driveLL).
    private void holdPosition() {
        Pose2D pose = pinpoint.getPosition();

        double dt = holdTimer.seconds(); // time since the last loop, for the "how fast" math
        holdTimer.reset();

        hold.update(
                POSE_X_SIGN * pose.getX(DistanceUnit.INCH),
                POSE_Y_SIGN * pose.getY(DistanceUnit.INCH),
                POSE_HEADING_SIGN * pose.getHeading(AngleUnit.RADIANS),
                dt);

        setDrivePowers(hold.outX, hold.outY, hold.outR);
    }

    public boolean isLocked() {
        return lockEnable;
    }

    public void pinpointTelemetry(Telemetry telemetry) {
        // Raw Pinpoint numbers, always shown, so you can do the push-it-by-hand sign check.
        Pose2D pose = pinpoint.getPosition();
        // Should say READY. Anything else (pod not detected, calibrating, IMU fault) explains bad numbers.
        // If Android Studio underlines getDeviceStatus, delete this one line.
        telemetry.addData("Pinpoint status: ", pinpoint.getDeviceStatus());
        telemetry.addData("Pose X (in, + = forward): ", pose.getX(DistanceUnit.INCH));
        telemetry.addData("Pose Y (in, + = left): ", pose.getY(DistanceUnit.INCH));
        telemetry.addData("Pose Heading (deg, + = CCW): ", pose.getHeading(AngleUnit.DEGREES));

        if (lockEnable) {
            telemetry.addLine("POSITION LOCKED");
            telemetry.addData("Lock error forward (in): ", hold.errForward);
            telemetry.addData("Lock error left (in): ", hold.errLeft);
            telemetry.addData("Lock error heading (deg): ", Math.toDegrees(hold.errHeading));
        }
    }

    // ---------------------------------------------------------------- defender

    // B button. A press while it is down raises it; a press while it is up (or still rising)
    // lowers it.
    public void toggleDefender(boolean pressed) {
        if (!pressed) return;

        if (defenderState == DefenderState.DOWN || defenderState == DefenderState.LOWERING) {
            defenderStartPos = defender.getCurrentPosition();
            defenderState = DefenderState.RAISING;
        } else {
            defenderState = DefenderState.LOWERING;
        }
        defenderTimer.reset();
    }

    public boolean isDefenderUp() {
        return defenderState == DefenderState.RAISING || defenderState == DefenderState.UP;
    }

    // Call every loop.
    public void updateDefender() {
        switch (defenderState) {
            case RAISING:
                defender.setPower(-DEFENDER_RAISE_POWER); // negative is up
                if (defenderTimer.seconds() >= DEFENDER_MOVE_SECONDS) {
                    // Remember where "up" ended. Also note which way the encoder counted while
                    // going up, so the hold below works whether it counts up or down.
                    defenderUpPos = defender.getCurrentPosition();
                    defenderUpSign = (int) Math.signum(defenderUpPos - defenderStartPos);
                    defender.setPower(0);
                    defenderState = DefenderState.UP;
                }
                break;

            case UP:
                if (defenderUpSign == 0) { // encoder never moved: can't tell if it sagged
                    defender.setPower(0);
                    break;
                }
                // positive sag = it has slipped back toward down
                int sag = (defenderUpPos - defender.getCurrentPosition()) * defenderUpSign;
                defender.setPower(sag > DEFENDER_DEADBAND ? -DEFENDER_RAISE_POWER : 0);
                break;

            case LOWERING:
                if (defenderTimer.seconds() < DEFENDER_MOVE_SECONDS) {
                    defender.setPower(DEFENDER_LOWER_POWER);
                } else {
                    defender.setPower(0);
                    defenderState = DefenderState.DOWN;
                }
                break;

            default: // DOWN
                defender.setPower(0);
                break;
        }
    }

    // ---------------------------------------------------------------- shooter / intake

    public void spinFlywheel(double target) {
        if (target <= 0) {
            flyWheel.setVelocity(0);
            return;
        }
        if (Math.abs(flyWheel.getVelocity()) > target) flyWheel.setVelocity(0);
        else flyWheel.setVelocity(target);
    }

    public void shootOnKey(float gamepadControl, float maxVel) {
        spinFlywheel(gamepadControl * maxVel);
    }

    public void autoShoot(LinearOpMode opMode, double target, double feedSeconds) {
        ElapsedTime t = new ElapsedTime();
        intake.setVelocity(2800);
        indexer.setPosition(INDEXER_REST);

        // spin up (3 s timeout so it can't hang)
        while (opMode.opModeIsActive() && t.seconds() < 3
                && Math.abs(Math.abs(flyWheel.getVelocity()) - target) > 40) {
            spinFlywheel(target);
        }

        // feed while the flywheel keeps being controlled
        indexer.setPosition(INDEXER_LIFT);
        t.reset();
        while (opMode.opModeIsActive() && t.seconds() < feedSeconds) {
            spinFlywheel(target);
        }

        flyWheel.setVelocity(0);
        intake.setVelocity(0);
        indexer.setPosition(INDEXER_REST);
    }

    public void autoIntakeStartStop(boolean startStop) {
        intake.setVelocity(startStop ? 2800 : 0);
    }

    public void intakeOnKey(float gamepadControl) {
        intake.setVelocity(gamepadControl * 2800);
    }

    public void liftBalls(int gamepadControl) {
        indexer.setPosition(gamepadControl == 0 ? INDEXER_LIFT : INDEXER_REST);
    }
}