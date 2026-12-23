package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;

public class Blocker {

    private ServoImplEx leftBlockerServoByIntakeMotor;
    private ServoImplEx rightBlockerServo;

    private double leftDownPosition = 0.1;
    private double leftUpPosition = 0.6;
    private double rightDownPosition = 0.9;
    private double rightUpPosition = 0.4;

    public void init(HardwareMap hwMap) {
        leftBlockerServoByIntakeMotor = hwMap.get(ServoImplEx.class, "leftBlockerServo");
        rightBlockerServo = hwMap.get(ServoImplEx.class, "rightBlockerServo");
    }

    public void blockerUp() {
        leftBlockerServoByIntakeMotor.setPosition(leftUpPosition);
        rightBlockerServo.setPosition(rightUpPosition);
    }

    public void blockerDown() {
        leftBlockerServoByIntakeMotor.setPosition(leftDownPosition);
        rightBlockerServo.setPosition(rightDownPosition);
    }

    public void blockerOff() {
        leftBlockerServoByIntakeMotor.setPwmDisable(); // Disables PWM signal to left servo
        rightBlockerServo.setPwmDisable(); // Disables PWM signal to right servo
    }
}
