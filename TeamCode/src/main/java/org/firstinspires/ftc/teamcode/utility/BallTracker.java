package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;

public class BallTracker extends util {
    public static ArrayList<Integer> ballpos = new ArrayList<>();
    public static String alignment = "intake";

    public BallTracker(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry);
    }
// The alignment will be different, since intake/outtake cannot both have a ball at the same time.
// The balls are tracked clockwise, with the point of alignment as first index in the ArrayList.

    public void setAlignment(String alignment) {
        if (alignment.equals("intake") || alignment.equals("outtake")) {
            BallTracker.alignment = alignment;
            selector.setPosition(selector.getPosition()-((double) 1/3));
            int first = ballpos.remove(0);
            ballpos.add(2,first);
        } else {
            tele.addData("Bad Direction:","only intake/outtake ok");
            tele.update();
        }

    }

    public void swapAlignment() {
        if (alignment.equals("intake")) {
            BallTracker.alignment = "outtake";
        } else {
            BallTracker.alignment = "intake";
        }
    }

// Turn right is clockwise turn; left is counterclockwise. Think of it looking at the turning
// mechanism from above.

    public void turnRight() { // move all values one unit to the right by placing last element in first
        int last = ballpos.remove(2);
        ballpos.add(0,last);
        selector.setDirection(Servo.Direction.REVERSE);
        selector.setPosition(selector.getPosition()-((double) 1 /3)); // This needs editing so it guarantees
        // sorter can rotate in proper directions
    }

    public void turnLeft() { // reverse of turnright
        int first = ballpos.remove(0);
        ballpos.add(2,first);
        selector.setDirection(Servo.Direction.FORWARD);
        selector.setPosition(selector.getPosition()+((double) 1 /3));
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

}
