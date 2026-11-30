package org.firstinspires.ftc.teamcode.Tests.TestHw;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class RevTestHw {
    public DcMotor flywheel;

    public void declareHardware(HardwareMap hwMap) {
        flywheel = hwMap.get(DcMotor.class, "flywheel");
    }
}