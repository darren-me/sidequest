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

        auto.motor.setPower(1);
        while (opModeIsActive()) {
            auto.ll.loop();
            telemetry.addData("Avg Tx",auto.ll.txAvgVal);
            telemetry.addData("Raw Tx",auto.ll.tx);
            telemetry.update();
        }
    }
}
