package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

/**
 class containing BallColorDetection, takes parameters cycles and time
 cycles = how many times the color is taken
 takes the average r, g, b of the sensor and calculates ball color
 (might need to change later based on te sting)
 */
public class BallColorDetection {
    private final NormalizedColorSensor cs;
    final double greenMin = 0.5; // change as neede dNOOO
    final double purpleMin = 0.2;
    final double alphaMin = 0.075;
    //final double alphaMax = 0.6; only if its cooked and detects the barrier

    public BallColorDetection(HardwareMap hardwareMap) {
        cs = hardwareMap.get(NormalizedColorSensor.class, "test_color");
    }

    public int getColor(int cycles) {
        double avgR = 0;
        double avgG = 0;
        double avgB = 0;

        for (int i = 0; i < cycles; i++) {
            NormalizedRGBA colors = cs.getNormalizedColors();
            avgR += colors.red;
            avgG += colors.green;
            avgB += colors.blue;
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
            return 2; // green (because darren said so)
        } else if (avgB > avgG && avgR > purpleMin && avgB > purpleMin) {
            return 1; // purple
        } else {
            return 0; // NO
        }
    }

    public boolean ballExists(int cycles) {
        double avgR = 0;
        double avgG = 0;
        double avgB = 0;
        double avgAlpha = 0;

        for (int i = 0; i < cycles; i++) {
            NormalizedRGBA colors = cs.getNormalizedColors();
            avgR += colors.red;
            avgG += colors.green;
            avgB += colors.blue;
            avgAlpha += colors.alpha;
        }

        avgR /= cycles;
        avgG /= cycles;
        avgB /= cycles;
        avgAlpha /= cycles;
        double sum = avgR + avgG + avgB;
        if (avgR + avgG + avgB != 0) {
            avgR /= sum;
            avgG /= sum;
            avgB /= sum;
        }

        // NO
        if (avgG > avgR && avgG > avgB && avgG > greenMin || avgAlpha > alphaMin) {
            return true; // green (because darren said so)
        } else return avgB > avgG && avgR > purpleMin && avgB > purpleMin; // purple
    }
}