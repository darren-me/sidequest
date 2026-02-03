package org.firstinspires.ftc.teamcode.newauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.HardwareInit;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;

@Autonomous(name="ShootTest")
public class ShootTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        //HardwareInit hardware = new HardwareInit(hardwareMap,telemetry);
        RobotFunctions auto = new RobotFunctions(hardwareMap,telemetry);

        waitForStart();

        if (opModeIsActive()) {
            auto.shootV3blue(this,1800, 2);
        }
    }
}
