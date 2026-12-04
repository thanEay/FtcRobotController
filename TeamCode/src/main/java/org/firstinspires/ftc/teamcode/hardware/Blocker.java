package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Blocker {

    private Servo leftBlockerServoByIntakeMotor;
    private Servo rightBlockerServo;

    private double leftDownPosition = 0.1;
    private double leftUpPosition = 0.5;
    private double rightDownPosition = 0.9;
    private double rightUpPosition = 0.5;

    public void init(HardwareMap hwMap) {
        leftBlockerServoByIntakeMotor = hwMap.get(Servo.class, "leftBlockerServo");
        rightBlockerServo = hwMap.get(Servo.class, "rightBlockerServo");
    }

    public void blockerUp() {
        leftBlockerServoByIntakeMotor.setPosition(leftUpPosition);
        rightBlockerServo.setPosition(rightUpPosition);
    }

    public void blockerDown() {
        leftBlockerServoByIntakeMotor.setPosition(leftDownPosition);
        rightBlockerServo.setPosition(rightDownPosition);
    }
}
