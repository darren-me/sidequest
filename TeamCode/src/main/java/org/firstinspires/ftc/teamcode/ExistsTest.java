package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import org.firstinspires.ftc.teamcode.utility.BallColorDetection;

@TeleOp
public class ExistsTest extends LinearOpMode {
    private NormalizedColorSensor test_color;
    private BallColorDetection balls;

    @Override
    public void runOpMode() {
        test_color = hardwareMap.get(NormalizedColorSensor.class, "test_color");
        balls = new BallColorDetection(hardwareMap);

        waitForStart();

        while (opModeIsActive()) {
            long startTime = System.currentTimeMillis();
            boolean col = balls.ballExists(2);
            NormalizedRGBA colors = test_color.getNormalizedColors();
            telemetry.addData("Ball inside", col);
            telemetry.addData("R", colors.red);
            telemetry.addData("G", colors.green);
            telemetry.addData("B", colors.blue);
            telemetry.addData("Alpha", colors.alpha);
            telemetry.addData("That just took", System.currentTimeMillis() - startTime);
            telemetry.update();
        }
    }
}

