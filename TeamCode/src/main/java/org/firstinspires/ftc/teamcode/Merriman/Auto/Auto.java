package org.firstinspires.ftc.teamcode.Merriman.Auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Merriman.Hardware.Hardware;

@Autonomous(name="Basic Auto", group="Autonomous")
public class Auto extends LinearOpMode {

    Hardware hw = new Hardware();

    static final int MAX_AUTON = 2;
    int autonNumber = 1;

    @Override
    public void runOpMode() {
        // Set hardware up during init so Play starts moving immediately
        hw.declareHardware(hardwareMap);

        // isStarted/isStopRequested lets Stop work during init (the old loop never exited)
        while (!isStarted() && !isStopRequested())
        {
            if (gamepad1.dpadRightWasPressed() && autonNumber < MAX_AUTON)
            {
                autonNumber++;
            }
            if (gamepad1.dpadLeftWasPressed() && autonNumber > 1)
            {
                autonNumber--;
            }
            telemetry.addData("Auto Program: ", autonNumber);
            telemetry.update();
        }

        if (isStopRequested()) return;

        if (autonNumber == 1) // hive up
        {
            // Shoot and Park
            hw.toggleDefender(true);
            hw.updateDefender();
            hw.autoShoot(this, 1550, 3);
            hw.driveTime(this, -0.7F, 0.2F, 0, 0.8F);
            hw.driveTime(this, -0.50F, 1, 0, 1.05F);
            hw.driveTime(this, 0.0F, 0.6F, 0, 1.0F);
            hw.driveTime(this, -0.2F, 0.0F, 0.0F, 0.1F);
        }

        if(autonNumber == 2)
        {
            hw.driveTime(this, 0.0F, 0.5F, 0.0F, 0.5F);
            hw.driveTime(this, 0.6F, 0.0F, 0.0F, 0.65F);
        }
    }
}