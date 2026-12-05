package org.firstinspires.ftc.teamcode.Lamonica.Hardware;

import static com.qualcomm.robotcore.hardware.DcMotor.RunMode.RUN_USING_ENCODER;
import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;
import static com.qualcomm.robotcore.hardware.DcMotorSimple.Direction.REVERSE;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

// Robot B has no Limelight, so this no longer extends LimeLight
public class HardwareB {

    ElapsedTime Movetimer = new ElapsedTime();
    public DcMotor frontRight;
    public DcMotor frontLeft;
    public DcMotor backRight;
    public DcMotor backLeft;
    public DcMotorEx intake;
    public DcMotorEx flyWheel;
    public CRServo indexer;
    public IMU imu;

    public void declareHardware(HardwareMap hwMap) {
        frontRight = hwMap.get(DcMotor.class, "frontRight");
        frontLeft = hwMap.get(DcMotor.class, "frontLeft");
        backRight = hwMap.get(DcMotor.class, "backRight");
        backLeft = hwMap.get(DcMotor.class, "backLeft");
        indexer = hwMap.get(CRServo.class, "indexer");
        intake = hwMap.get(DcMotorEx.class, "intake");
        flyWheel = hwMap.get(DcMotorEx.class, "flyWheel");

        flyWheel.setDirection(REVERSE);
        intake.setDirection(REVERSE);

        flyWheel.setZeroPowerBehavior(BRAKE);
        flyWheel.setMode(RUN_USING_ENCODER);
        backRight.setDirection(REVERSE);

        frontLeft.setZeroPowerBehavior(BRAKE);
        frontRight.setZeroPowerBehavior(BRAKE);
        backRight.setZeroPowerBehavior(BRAKE);
        backLeft.setZeroPowerBehavior(BRAKE);

        imu = hwMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                RevHubOrientationOnRobot.LogoFacingDirection.UP;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD;

        RevHubOrientationOnRobot orientationOnRobot = new
                RevHubOrientationOnRobot(logoDirection, usbDirection);
        imu.initialize(new IMU.Parameters(orientationOnRobot));
    }

    private void setDrivePowers(double x, double y, double r) {
        frontRight.setPower(-x + y - r);
        frontLeft.setPower(-x - y - r);
        backRight.setPower(-x - y + r);
        backLeft.setPower(x - y - r);
    }

    public void drive(float x, float y, float r) {
        setDrivePowers(x, y, r);
    }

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

        // spin up (3 s timeout so it can't hang)
        while (opMode.opModeIsActive() && t.seconds() < 3
                && Math.abs(Math.abs(flyWheel.getVelocity()) - target) > 40) {
            spinFlywheel(target);
        }

        indexer.setPower(1);
        t.reset();
        while (opMode.opModeIsActive() && t.seconds() < feedSeconds) {
            spinFlywheel(target);
        }

        flyWheel.setVelocity(0);
        intake.setVelocity(0);
        indexer.setPower(0);
    }

    public void autoIntakeStartStop(boolean startStop) {
        intake.setVelocity(startStop ? 2800 : 0);
    }

    public void intakeOnKey(float gamepadControl) {
        intake.setVelocity(gamepadControl * 2800);
    }

    public void indexOnkey(float gamepadControl) {
        indexer.setPower(gamepadControl);
    }

    public void driveTime(LinearOpMode opMode, float x, float y, float r, float time) {
        Movetimer.reset();
        while (opMode.opModeIsActive() && Movetimer.seconds() < time) {
            setDrivePowers(x, y, r);
        }
        setDrivePowers(0, 0, 0);
    }

    public void driveFieldRel(float x, float y, float r) {
        float robotHeading = (float) imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        float rotX = (float) (x * Math.cos(-robotHeading) - y * Math.sin(-robotHeading));
        float rotY = (float) (x * Math.sin(-robotHeading) + y * Math.cos(-robotHeading));

        drive(rotX, -rotY, r);
    }
}