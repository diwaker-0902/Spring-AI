package com.example.llm_integration.aitools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class CalculatorTool {

    @Tool(
        name = "calculator",
        description = "A tool for performing basic arithmetic operations such as addition, subtraction, multiplication, division, modulus, and power."
    )

    public double calculate(

        @ToolParam(description = "Operations : add, subtract, multiply, divide, modulus, power.")
        String operation, 
        
        @ToolParam(description = "First number for the operation.")
        double a, 
        
        @ToolParam(description = "Second number for the operation.")
        double b) {

        System.out.println("CalculatorTool called with operation: " + operation + ", a: " + a + ", b: " + b);

        if (operation.equals("add")) {
            return a + b;
        } else if (operation.equals("subtract")) {
            return a - b;
        } else if (operation.equals("multiply")) {
            return a * b;
        } else if (operation.equals("modulus")) {
            if (b != 0) {
                return a % b;
            } else {
                throw new IllegalArgumentException("Modulus by zero is not allowed.");
            }
        } else if (operation.equals("power")) {
            return Math.pow(a, b);
        } else if (operation.equals("divide")) {
            if (b != 0) {
                return a / b;
            } else {
                throw new IllegalArgumentException("Division by zero is not allowed.");
            }
        } else {
            throw new IllegalArgumentException("Invalid operation: " + operation);
        }
    }
}
