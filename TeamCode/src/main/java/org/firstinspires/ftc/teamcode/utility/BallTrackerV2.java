package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;
// Ball intakePosition tracker goes: 0--> empty; 1--> purple; 2--> green

public class BallTrackerV2 extends util {
    public ArrayList<Integer> ballpos = new ArrayList<>(3);
    private int intakePosition = 0; // index of list for current voltage value
    private int outtakePosition = 0;
    private final Intake intake;
    private final BallColorDetection color;
    ArrayList<Double> intakePositions = new ArrayList<>();
    ArrayList<Double> outtakePositions = new ArrayList<>();

    public BallTrackerV2(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry);
        intake = new Intake(hardwareMap, telemetry);
        color = new BallColorDetection(hardwareMap);
        selector.scaleRange(0, 1.0); // tune second value until its an optimal value for the servo
        for (int i = 0; i < 3; i++) {
            intakePositions.add(i, 0.2+(i*0.4));
        }
        for (int i = 0; i < 3; i++) {
            outtakePositions.add(i, (i*0.4));
        }
    }


    public void turnToEmpty() {
        turnToColor(0);
    }

    public void turnToColor(int color) {
        if (ballpos.contains(color)) {
            outtakePosition = ballpos.indexOf(color);
            selector.setPosition(outtakePositions.get(outtakePosition));
        }
    }

    public void turnToNextIntake() {
        intakePosition = (intakePosition + 1) % 3;
        selector.setPosition(intakePositions.get(intakePosition));
    }

    public void turnToNextOuttake() {
        outtakePosition = (outtakePosition + 1) % 3;
        selector.setPosition(outtakePositions.get(outtakePosition));
    }

    public void intakeElement(int element) {
        ballpos.set(0, element); // Sets intake slot to whatever color it is
    }

    public void outtakeElement() {
        ballpos.set(0, 0); // Sets outtake slot to empty
    }
    public void getBalls(int number) {
        int collected = 0;
        intake.setFast();
        intake.startIntake(false);
        while (collected != number) {
            int col = color.getColor(10, 0);
            if (col != 0) {
                //intakeElement(col);
                turnToNextIntake();
                collected++;
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}