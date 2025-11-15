package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import java.time.LocalDateTime;

public class BallColorDetection {
    private final NormalizedColorSensor cs;
    final double greenMin = 0.4;
    final double purpleMin = 0.2;

    public BallColorDetection(HardwareMap hardwareMap) {
        cs = hardwareMap.get(NormalizedColorSensor.class, "test_color");
    }

    public int getColor(int cycles, int time) {
        double avgR = 0;
        double avgG = 0;
        double avgB = 0;

        LocalDateTime currentDateTime = LocalDateTime.now();


        for (int i = 0; i < cycles; i++) {
            NormalizedRGBA colors = cs.getNormalizedColors();
            avgR += colors.red;
            avgG += colors.green;
            avgB += colors.blue;
            try {
                Thread.sleep(time);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        avgR /= cycles;
        avgG /= cycles;
        avgB /= cycles;
        double sum = avgR + avgG + avgB;
        if (avgR + avgG + avgB != 0) {
            avgR /= sum;
            avgG /= sum;
            avgB /= sum;
        }

        if (avgG > avgR && avgG > avgB && avgG > greenMin) {
            return 2; // g (because darren said so)
        } else if (avgB > avgG && avgR > purpleMin && avgB > purpleMin) {
            return 1; // p
        } else {
            return 0; // n
        }
    }
}
