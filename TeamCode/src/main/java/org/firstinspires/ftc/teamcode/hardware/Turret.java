package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

public class Turret {

    private DcMotorEx turretFlywheelMotor;
    private Servo turretServo;
    private double flywheelSpeed;
    public double ticksPerRevolution = 28;

    public void init(HardwareMap hwMap) {
        turretFlywheelMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); // Resets encoder
        turretFlywheelMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER); // Sets run mode
        turretFlywheelMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // When velocity is 0, will automatically stop
        setPIDFCoefficients(2.200, 0.0, 0.0, 15.202); // Applies tuned PIDF coefficients to both motors
    }

    public void setPIDFCoefficients(double p, double i, double d, double f) { // Applies PIDF coefficients to both motors
        PIDFCoefficients coefficients = new PIDFCoefficients(p, i, d, f); // Creates PIDF coefficients object
        turretFlywheelMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients); // Applies PIDF to left motor
    }
}
