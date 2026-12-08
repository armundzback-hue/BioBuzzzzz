package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "robotxcodeV1", group = "Linear Opmode")
public class robotxcodeV1 extends LinearOpMode {

    // Motoare Sasiu (435 RPM)
    private DcMotor frontLeft, frontRight, backLeft, backRight;

    // Motoare Mecanisme
    private DcMotor intakeFront; // 435 RPM
    private DcMotor intakeMid;   // 1150 RPM
    private DcMotor feeder;      // 1150 RPM
    private DcMotor shooter;     // 6000 RPM

    // Variabile pentru toggle la shooter
    private boolean shooterOn = false;
    private boolean lastXState = false;

    @Override
    public void runOpMode() {
        // 1. Mapare Hardware (trebuie sa coincida cu numele din Driver Hub)
        frontLeft   = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight  = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft    = hardwareMap.get(DcMotor.class, "backLeft");
        backRight   = hardwareMap.get(DcMotor.class, "backRight");

        intakeFront = hardwareMap.get(DcMotor.class, "intakeFront");
        intakeMid   = hardwareMap.get(DcMotor.class, "intakeMid");
        feeder      = hardwareMap.get(DcMotor.class, "feeder");
        shooter     = hardwareMap.get(DcMotor.class, "shooter");

        // 2. Directia motoarelor (de obicei stanga e inversata la sasiu)
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        // Schimba in REVERSE la oricare dintre acestea daca se invart invers la testare:
        intakeFront.setDirection(DcMotorSimple.Direction.FORWARD);
        intakeMid.setDirection(DcMotorSimple.Direction.FORWARD);
        feeder.setDirection(DcMotorSimple.Direction.FORWARD);
        shooter.setDirection(DcMotorSimple.Direction.FORWARD);

        // 3. Mod de franare (BRAKE pe sasiu ca sa nu alunece, FLOAT pe shooter ca sa nu forteze axul)
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        intakeFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeMid.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        feeder.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // 4. Folosim encoderele pe shooter ca sa tina turatia constanta chiar si cand scade bateria
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addData("Status", "Gata de start!");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // --- SASIU MECANUM (Stick Dreapta = Miscare, Stick Stanga = Rotire) ---
            double y  = -gamepad1.right_stick_y;      // Fata/Spate pe stick dreapta
            double x  = gamepad1.right_stick_x * 1.1; // Strafe stanga/dreapta pe stick dreapta
            double rx = gamepad1.left_stick_x;        // Rotire pe stick stanga

            // Multiplicator viteza (40% daca tii apasat A, 100% in rest)
            double speedMultiplier = gamepad1.a ? 0.4 : 1.0;

            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
            double flPower = ((y + x + rx) / denominator) * speedMultiplier;
            double blPower = ((y - x + rx) / denominator) * speedMultiplier;
            double frPower = ((y - x - rx) / denominator) * speedMultiplier;
            double brPower = ((y + x - rx) / denominator) * speedMultiplier;

            frontLeft.setPower(flPower);
            backLeft.setPower(blPower);
            frontRight.setPower(frPower);
            backRight.setPower(brPower);

            // --- INTAKE FATA + MIJLOC ---
            if (gamepad1.right_trigger > 0.1) {
                intakeFront.setPower(1.0);
                intakeMid.setPower(1.0);
            } else if (gamepad1.left_trigger > 0.1) {
                i1ntakeFront.setPower(-1.0);
                intakeMid.setPower(-1.0);
            } else {
                intakeFront.setPower(0.0);
                intakeMid.setPower(0.0);
            }

            // --- FEEDER (Urcare in shooter) ---
            if (gamepad1.right_bumper) {
                feeder.setPower(1.0);
            } else if (gamepad1.left_trigger > 0.1) {
                feeder.setPower(-1.0);
            } else {
                feeder.setPower(0.0);
            }

            // --- SHOOTER (Toggle pe butonul X) ---
            boolean currentXState = gamepad1.x;
            if (currentXState && !lastXState) {
                shooterOn = !shooterOn;
            }
            lastXState = currentXState;

            if (shooterOn) {
                shooter.setPower(1.0);
            } else {
                shooter.setPower(0.0);
            }

            // Telemetrie pe Driver Hub
            telemetry.addData("Shooter (6000 RPM)", shooterOn ? "PORNIT" : "OPRIT");
            telemetry.addData("Mod Viteza Sasiu", gamepad1.a ? "LENT (40%)" : "NORMAL (100%)");
            telemetry.update();
        }
    }
}