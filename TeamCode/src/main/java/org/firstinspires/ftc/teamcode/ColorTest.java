package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

@TeleOp
public class ColorTest extends LinearOpMode {
    private NormalizedColorSensor test_color;
    final double greenMin = 0.4;
    final double purpleMin = 0.2;

    @Override
    public void runOpMode() {
        test_color = hardwareMap.get(NormalizedColorSensor.class, "test_color");

        waitForStart();

        while (opModeIsActive()) {
            NormalizedRGBA colors = test_color.getNormalizedColors();
            double r = colors.red;
            double g = colors.green;
            double b = colors.blue;
            double sum = r + g + b;

            // calculate ratios because using actual values is unreliable
            if (sum > 0) {
                r /= sum;
                g /= sum;
                b /= sum;
            }

            telemetry.addData("Red", "%.3f", r);
            telemetry.addData("Green", "%.3f", g);
            telemetry.addData("Blue", "%.3f", b);

            if (g > r && g > b && g > greenMin) {
                telemetry.addData("Ball", "Green");
            } else if (b > g && r > purpleMin && b > purpleMin) {
                telemetry.addData("Ball", "Purple");
            } else {
                telemetry.addData("Ball", "Unknown");
            }

            telemetry.update();
        }
    }
}
