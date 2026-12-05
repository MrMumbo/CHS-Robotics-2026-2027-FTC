package org.firstinspires.ftc.teamcode.Tests.TestHw;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Libraries.Vision.LimeLight;

public class LimeLightHw extends LimeLight{
    public LimeLight limeLight = new LimeLight();

    public void declareHardware(HardwareMap hwMap) {
        limeLight.initLL(hwMap);
    }
}