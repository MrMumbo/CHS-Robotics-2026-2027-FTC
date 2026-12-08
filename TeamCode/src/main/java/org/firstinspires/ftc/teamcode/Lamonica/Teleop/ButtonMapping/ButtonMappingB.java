package org.firstinspires.ftc.teamcode.Lamonica.Teleop.ButtonMapping;

import com.qualcomm.robotcore.hardware.Gamepad;

public class ButtonMappingB {
    public float axialMovementX;

    public float axialMovementY;

    public float rotationalMovement;

    public float shootKey;

    public float intakeKey;

    public float indexKey;

    public boolean toggleLLAuto;

    public String name;

    public boolean switchAlliance;
    public void UpdateButtonMap(Gamepad controller, int driver)
    {
        if (driver == 0)
        {
            name = "Daylan";

            axialMovementX = controller.left_stick_x;

            axialMovementY = controller.left_stick_y;

            rotationalMovement = controller.right_stick_x;

            shootKey = controller.right_bumper ? 1.0f : 0.0f;

            intakeKey = controller.left_bumper ? 1.0f : 0.0f;
            if(controller.right_bumper)
            {
                intakeKey = controller.left_bumper ? -1.0f : 0.0f;
            }

            indexKey = controller.left_bumper ? 1F : 0F;


//            switchAlliance = controller.xWasPressed();
//
//            toggleLLAuto = controller.aWasPressed();
        }
        if (driver == 1)
        {
            name = "Ethan"; // hello :D - Dhar Mann

            axialMovementX = controller.left_stick_x;

            axialMovementY = controller.left_stick_y;

            rotationalMovement = controller.right_stick_x;

            shootKey = controller.right_trigger;

            intakeKey = controller.left_trigger;
            if(controller.right_bumper)
            {
                intakeKey = -controller.left_trigger;
            }

            indexKey = controller.left_bumper ? 1F : 0F;

//            switchAlliance = controller.xWasPressed();
//
//            toggleLLAuto = controller.aWasPressed();
        }
    }
}
