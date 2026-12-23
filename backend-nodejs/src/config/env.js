import dotenv from "dotenv";

dotenv.config();

export const config = {
  port: Number(process.env.PORT || 4000),
  dataFile: process.env.DATA_FILE || "./data/store.json",
  demoOtp: process.env.DEMO_OTP || "1234",
  corsOrigin: process.env.CORS_ORIGIN || "*"
};
