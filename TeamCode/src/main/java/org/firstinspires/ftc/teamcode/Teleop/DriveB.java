package org.firstinspires.ftc.teamcode.Teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Hardware.HardwareB;

@TeleOp(name = "DriveLogicB", group = "Teleop")
public class DriveB extends OpMode {
    private HardwareB hw = new HardwareB();
    private ButtonMappingB controller = new ButtonMappingB();
    int driver = 0;

    float MAXVEL = 2000;

    public void init() {
        hw.declareHardware(hardwareMap);
    }
//
    public void loop() {
        controller.UpdateButtonMap(gamepad1, driver);

        hw.drive(controller.axialMovementX, -controller.axialMovementY, controller.rotationalMovement);
        hw.indexOnkey(controller.indexKey);

        if (gamepad1.dpadRightWasPressed() && driver < 1) {
            driver++;
        }
        if (gamepad1.dpadLeftWasPressed() && driver > 0) {
            driver--;
        }

        if (gamepad1.dpadUpWasPressed())
        {
            MAXVEL = MAXVEL + 10;
        }
        if (gamepad1.dpadDownWasPressed())
        {
            MAXVEL = MAXVEL - 10;
        }
        hw.shootOnKey(controller.shootKey, MAXVEL);
        hw.intakeOnKey(controller.intakeKey);
        telemetry.addData("Button Map: ", controller.name);
        telemetry.addData("Button Map#: ", driver);
        telemetry.addLine("");
        telemetry.addData("MAXVEL: ", MAXVEL);
        telemetry.addData("Motor Wheel Vel: ", hw.flyWheel.getVelocity());
        telemetry.update();

    }
}


