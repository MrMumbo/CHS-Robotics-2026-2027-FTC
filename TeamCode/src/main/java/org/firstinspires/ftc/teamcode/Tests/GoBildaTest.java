package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Tests.TestHw.GoBildaHw;
@Disabled
@TeleOp(name="GoBildaTest", group="Tests")

public class GoBildaTest extends OpMode {
    GoBildaHw hw = new GoBildaHw();

    public void init()
    {
        hw.declareHardware(hardwareMap);
    }

    public void loop()
    {
        hw.shoot(gamepad1.left_stick_y);

        hw.intake(gamepad1.right_stick_y);
    }
}
