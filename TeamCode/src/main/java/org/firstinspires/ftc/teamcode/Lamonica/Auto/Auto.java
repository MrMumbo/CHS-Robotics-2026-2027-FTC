package org.firstinspires.ftc.teamcode.Lamonica.Auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Lamonica.Hardware.HardwareB;


@Autonomous (name = "Basic AutoB", group = "Autonomous")
public class Auto extends LinearOpMode {
    static final int MAX_AUTON = 6;
    private int autonNumber = 0;

    public void runOpMode()
    {
        HardwareB hw = new HardwareB();
        hw.declareHardware(hardwareMap);

        while(!isStarted() && !isStopRequested())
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


        if(autonNumber == 1) // hive up
        {
            // Shoot and Park
            hw.autoShoot(this, 1600, 3);
            hw.driveTime(this, -0.7F, 0.2F, 0, 0.8F);
            hw.driveTime(this, -0.50F, 1, 0, 1.05F);
            hw.driveTime(this, 0.0F, 0.6F, 0, 0.7F);
            hw.driveTime(this, -0.1F, 0.0F, 0.0F, .5F);
        }
        if(autonNumber == 2)
        {
            hw.driveTime(this, 0.0F, 0.5F, 0.0F, 0.5F);
            hw.driveTime(this, 0.6F, 0.0F, 0.0F, 0.65F);
        }
        if(autonNumber == 3)
        {
            hw.driveTime(this, .5F, .5F, 0.0F, 0.5F);
        }
        if(autonNumber == 4)
        {
            hw.autoShoot(this, 1600, 3);
            hw.driveTime(this, 1F, 1F, 0, 0F);
            hw.autoIntakeStartStop(true);
        }
        if(autonNumber == 5)
        {
            hw.autoShoot(this, 1600, 3);
        }
    }
}
