package org.firstinspires.ftc.teamcode.Merriman.Teleop;

import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Merriman.Hardware.Hardware;
import org.firstinspires.ftc.teamcode.Merriman.Teleop.ButtonMapping.ButtonMapping;

@TeleOp(name="Drive Logic", group="Teleop")
public class Drive extends OpMode {
    Hardware hw = new Hardware();
    ButtonMapping controller = new ButtonMapping();

    static final float DEFAULT_VEL = 1080;

    int driver = 0;
    boolean llEnabled = false;
    public int primeTagID = 0;
    public float MAXVEL = DEFAULT_VEL;

    @Override
    public void init() {
        hw.declareHardware(hardwareMap);
        hw.limeLight.startCamera();
        hw.limeLight.defineLLConstants(13, 33);
    }

    @Override
    public void loop() {
        hw.updatePinpoint();
        controller.UpdateButtonMap(gamepad1, driver);

        if (controller.toggleLLAuto) {
            llEnabled = !llEnabled;
            if (!llEnabled) {hw.limeLight.resetPrimeID();}
        }

        if (controller.switchAlliance)
        {
            hw.limeLight.updateAlliance(true);
            hw.limeLight.resetHiveHeights();
            hw.limeLight.resetPrimeID();
        }

        if (gamepad1.dpadRightWasPressed() && driver < 1)
        {
            driver ++;
        }
        if (gamepad1.dpadLeftWasPressed() && driver > 0)
        {
            driver --;
        }

        if (llEnabled)
        {
            hw.limeLight.updateVision();

            // Re-checked every loop: picks the farthest visible tag on this alliance's hive,
            // and keeps it until another tag is clearly farther. limeLight.primeID is the only
            // copy of the prime tag, so a reset anywhere can't leave Drive holding a stale one.
            hw.limeLight.grabTagValueAlliance(hw.limeLight.alliance, hw.limeLight.currentTip);

            int id = hw.limeLight.primeID;
            MAXVEL = (id == 0) ? DEFAULT_VEL : (float) hw.limeLight.updateVelocity(id);
        }
        else
        {
            hw.limeLight.resetPrimeID();
            MAXVEL = DEFAULT_VEL;
        }
        primeTagID = hw.limeLight.primeID;

        hw.toggleLock(controller.toggleLockedIn);          // Y: position lock on/off
        hw.toggleDefender(controller.toggleDefend);        // B: defender up/down
        hw.updateDefender();

        if (!llEnabled)
        {
            hw.drive(controller.axialMovementX, -controller.axialMovementY, controller.rotationalMovement);
        }
        else
        {
            hw.driveLL(controller.axialMovementX, -controller.axialMovementY, controller.rotationalMovement, primeTagID);
        }

        hw.shootOnKey(controller.shootKey, MAXVEL);
        hw.intakeOnKey(controller.intakeKey);

        hw.liftBalls(controller.flipperKey);

        hw.limeLight.printAlliance(telemetry);

        if (llEnabled)
        {
            telemetry.addData("PrimeLLTag = ", primeTagID);
            LLResultTypes.FiducialResult prime = hw.limeLight.getTag(primeTagID);
            if (prime != null)
            {
                telemetry.addData("Current Prime Tx = ", prime.getTargetXDegrees());
                telemetry.addData("Current Prime Range = ", hw.limeLight.getRange(primeTagID));
            }
            hw.limeLight.printTagIds(telemetry);
            hw.limeLight.printStatus(telemetry);
            telemetry.addLine("");

            hw.limeLight.grabHiveHeightDiagnostics(telemetry);
        }

        telemetry.addData("Button Map: ", controller.name);
        telemetry.addData("Button Map#: ", driver);
        telemetry.addLine("");
        telemetry.addData("MAXVEL: ", MAXVEL);
        telemetry.addData("Motor Wheel Vel: ", hw.flyWheel.getVelocity());
        telemetry.addData("Defender: ", hw.isDefenderUp() ? "UP" : "DOWN");
        telemetry.addData("Defender power: ", hw.defender.getPower());
        telemetry.addData("Defender pos: ", hw.defender.getCurrentPosition());
        hw.pinpointTelemetry(telemetry);
        telemetry.update();
    }

    @Override
    public void stop()
    {
        hw.limeLight.stopCamera();
    }
}
