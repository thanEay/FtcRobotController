package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

// This code uses the config file "Flywheel"

public class FlywheelPID {
    private DcMotorEx leftMotor; // Left flywheel motor
    private DcMotorEx rightMotor; // Right flywheel motor
    private double ticksPerRevolution = 28; // Found on the internet

    public void init(HardwareMap hwMap) { // Initializes flywheel hardware and motor modes
        leftMotor = hwMap.get(DcMotorEx.class, "leftFlywheelMotor"); // Hardware mapping for left motor
        rightMotor = hwMap.get(DcMotorEx.class, "rightFlywheelMotor"); // Hardware mapping for right motor

        // Ensures that the motors start at zero revolutions at initialization
        leftMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); // Resets left motor encoder
        leftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER); // Sets left motor run mode
        rightMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); // Resets right motor encoder
        rightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER); // Sets right motor run mode
        rightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // When off, will automatically stop
        leftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // When off, will automatically stop

        // Apply initial PIDF coefficients synchronized with FlywheelPIDFTuner (P=4.200, I=0.0, D=0.0, F=15.202)
        setPIDFCoefficients(4.200, 0.0, 0.0, 15.202); // Applies PIDF coefficients to both motors
    }

    public void setTargetRPM(double rpm) { // Sets flywheel target velocity in RPM using PID velocity control
        double ticksPerSecond = rpm * ticksPerRevolution / 60.0; // Converts RPM to ticks per second
        leftMotor.setVelocity(-ticksPerSecond); // Sets left motor velocity with negative direction
        rightMotor.setVelocity(ticksPerSecond); // Sets right motor velocity with positive direction
    }

    public void stopFlywheel() { // Stops both flywheel motors
        leftMotor.setVelocity(0.0); // Sets left motor velocity to zero
        rightMotor.setVelocity(0.0); // Sets right motor velocity to zero
    }

    public double getFlywheelRevolutions() { // Get the number of flywheel revolutions. Only checks one motor because they are connected on one shaft and expected to have identical absolute values.
        return leftMotor.getCurrentPosition() / ticksPerRevolution; // Normalizing ticks to revolutions. For a gear ratio, multiply by X:1 ratio. For example, ...PerRevolution * 4; for a 4:1 ratio.
    }

    public void resetFlywheelRevolutions(){ // Reset encoders
        leftMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); // Resets left motor encoder
        leftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER); // Sets left motor run mode
        rightMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); // Resets right motor encoder
        rightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER); // Sets right motor run mode
    }

    public void setPIDFCoefficients(double p, double i, double d, double f) { // Applies PIDF coefficients to both motors
        PIDFCoefficients coefficients = new PIDFCoefficients(p, i, d, f); // Creates PIDF coefficients object
        leftMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients); // Applies PIDF to left motor
        rightMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients); // Applies PIDF to right motor
    }

    public double getLeftMotorRPM() { // Gets left motor velocity in RPM
        return Math.abs(leftMotor.getVelocity()) * 60.0 / ticksPerRevolution; // Converts ticks per second to RPM
    }

    public double getRightMotorRPM() { // Gets right motor velocity in RPM
        return Math.abs(rightMotor.getVelocity()) * 60.0 / ticksPerRevolution; // Converts ticks per second to RPM
    }

    public double getAverageRPM() { // Gets arithmetic mean RPM of both motors
        return (getLeftMotorRPM() + getRightMotorRPM()) / 2.0; // Returns average RPM of left and right motors
    }

}
