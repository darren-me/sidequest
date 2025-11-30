package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.CRServo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.AxonServo;

import java.util.ArrayList;

// Ball position tracker goes: 0--> empty; 1--> purple; 2--> green

public class BallTracker extends util {
    public static ArrayList<Integer> ballpos = new ArrayList<>();
    public final AxonServo axonServo;
    private final double[] intakePositions = {0.55, 1.65, 2.75};
    private final double[] outtakePositions = {0,1.1,2.2};
    private boolean intakeAlign = false; //which list (which alignment is sorter at)
    private int position = 0; // index of list for current voltage value

    public BallTracker(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry);
        axonServo = new AxonServo();
        axonServo.rotate(selector,selectorInfo,0,0.7);
    }
// The alignment will be different, since intake/outtake cannot both have a ball at the same time.
// The balls are tracked clockwise, with the point of alignment as first index in the ArrayList.
// Index 0 will always be whatever the thing is aligned to.

    public double[] positions(boolean intakeAlign) {
        if (intakeAlign) {
            return intakePositions;
        } else {
            return outtakePositions;
        }
    }

    public void swapAlignment(boolean alignIntake) { // true if you are at intake align
        if (alignIntake) {
            if (position<2) {position ++; } else {position = 0; }
            axonServo.rotate(selector,selectorInfo,positions(!intakeAlign)[position],0.7);
            intakeAlign = !intakeAlign;
            int first = ballpos.remove(0);
            ballpos.add(2, first);
        } else {
            axonServo.rotate(selector,selectorInfo,positions(!intakeAlign)[position],0.7);
            intakeAlign = !intakeAlign;
            int first = ballpos.remove(0);
            ballpos.add(2, first);
        }
    }

// Turn right is clockwise turn; left is counterclockwise. Think of it looking at the turning
// mechanism from above.

    public void turnRight() { // move all values one unit to the right by placing last element in first
        int last = ballpos.remove(2);
        ballpos.add(0,last);
        if (position < 2) {position++; } else {position = 0; }
        axonServo.rotate(selector,selectorInfo,positions(intakeAlign)[position],0.7);
        // sorter can rotate in proper directions
    }

    public void turnLeft() { // reverse of turnright
        int first = ballpos.remove(0);
        ballpos.add(2,first);
        if (position > 0) {position--; } else {position = 2; }
        axonServo.rotate(selector, selectorInfo, positions(intakeAlign)[position],0.7);
    }

    public void turnToEmpty() {
        if (ballpos.get(1) == 0) {
            turnLeft();
        } else if (ballpos.get(2) == 0) {
            turnRight();
        } else {
            assert true;
        }
    }

    public void intakeElement(int element) {
        ballpos.set(0,element); // Sets intake slot to whatever color it is
    }

    public void outtakeElement() {
        ballpos.set(0,0); // Sets outtake slot to empty
    }
}
