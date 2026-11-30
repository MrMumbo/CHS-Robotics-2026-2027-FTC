package org.firstinspires.ftc.teamcode.Hardware.LED;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.LED;

import org.firstinspires.ftc.teamcode.Hardware.LED.Prisim.Color;
import org.firstinspires.ftc.teamcode.Hardware.LED.Prisim.GoBildaPrismDriver;
import org.firstinspires.ftc.teamcode.Hardware.LED.Prisim.PrismAnimations;

public class PrisimLED {
    public GoBildaPrismDriver prism;
    public void initPrisim(HardwareMap hwMap, int LEDLength)
    {
        prism = hwMap.get(GoBildaPrismDriver.class, "prisim");

        prism.setStripLength(LEDLength);
        prism.clearAllAnimations();
        prism.setTargetFPS(60);
    }

    public void showColorGreen(int section, int mode)
    {
        if (mode == 1)
        {
            PrismAnimations.Solid background = new PrismAnimations.Solid(Color.GREEN);

            background.setBrightness(50);
            if (section == 1)
            {
                background.setStartIndex(0);
                background.setStopIndex(11);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, background);
            }
            if(section == 2)
            {
                background.setStartIndex(12);
                background.setStopIndex(17);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_1, background);
            }
        }
        else
        {
            PrismAnimations.Blink background = new PrismAnimations.Blink(Color.GREEN);

            background.setBrightness(50);
            if (section == 1)
            {
                background.setStartIndex(0);
                background.setStopIndex(11);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, background);
            }
            if(section == 2)
            {
                background.setStartIndex(12);
                background.setStopIndex(17);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_1, background);
            }
        }
    }

    public void showColorBlue(int section, int mode)
    {
        if (mode == 1)
        {
            PrismAnimations.Solid background = new PrismAnimations.Solid(Color.BLUE);

            background.setBrightness(50);
            if (section == 1)
            {
                background.setStartIndex(0);
                background.setStopIndex(11);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, background);
            }
            if(section == 2)
            {
                background.setStartIndex(12);
                background.setStopIndex(17);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_1, background);
            }
        }
        else
        {
            PrismAnimations.Blink background = new PrismAnimations.Blink(Color.BLUE);

            background.setBrightness(50);
            if (section == 1)
            {
                background.setStartIndex(0);
                background.setStopIndex(11);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, background);
            }
            if(section == 2)
            {
                background.setStartIndex(12);
                background.setStopIndex(17);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_1, background);
            }
        }
    }

    public void showColorRed(int section, int mode)
    {
        if (mode == 1)
        {
            PrismAnimations.Solid background = new PrismAnimations.Solid(Color.RED);

            background.setBrightness(50);
            if (section == 1)
            {
                background.setStartIndex(0);
                background.setStopIndex(11);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, background);
            }
            if(section == 2)
            {
                background.setStartIndex(12);
                background.setStopIndex(17);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_1, background);
            }
        }
        else
        {
            PrismAnimations.Blink background = new PrismAnimations.Blink(Color.RED);

            background.setBrightness(50);
            if (section == 1)
            {
                background.setStartIndex(0);
                background.setStopIndex(11);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, background);
            }
            if(section == 2)
            {
                background.setStartIndex(12);
                background.setStopIndex(17);
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_1, background);
            }
        }
    }
}
