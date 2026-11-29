
import os
import json
import math
from datetime import datetime
from flask import Flask, request, jsonify
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestRegressor
from sklearn.metrics import mean_absolute_error, mean_squared_error

app = Flask(__name__)

@app.after_request
def add_cors(response):
    response.headers['Access-Control-Allow-Origin'] = '*'
    response.headers['Access-Control-Allow-Headers'] = '*'
    response.headers['Access-Control-Allow-Methods'] = '*'
    return response

# =====================================================================
# FEATURE ENGINEERING & MODEL TRAINING
# =====================================================================

def build_feature_dataset(monthly_records):
    """
    Given a list of monthly records:
    [
      {"year": 2025, "month": 11, "categoryId": 1, "budget": 50000, "expense": 42000},
      ...
    ]
    Generates time-series lag and rolling features.
    """
    df = pd.DataFrame(monthly_records)
    if df.empty or len(df) < 4:
        return None, None, None, None

    # Ensure chronological order
    df = df.sort_values(by=["year", "month"]).reset_index(drop=True)

    # Feature 1: Previous monthly expense (Lag 1)
    df["lag_1_expense"] = df["expense"].shift(1)
    # Feature 2: Lag 2
    df["lag_2_expense"] = df["expense"].shift(2)
    # Feature 3: Lag 3
    df["lag_3_expense"] = df["expense"].shift(3)

    # Feature 4: Previous budget
    df["lag_1_budget"] = df["budget"].shift(1)

    # Feature 5: Rolling 3-month average expense
    df["rolling_3m_avg"] = df["expense"].shift(1).rolling(window=3, min_periods=1).mean()

    # Feature 6: Rolling 6-month average expense
    df["rolling_6m_avg"] = df["expense"].shift(1).rolling(window=6, min_periods=1).mean()

    # Feature 7: Previous month budget utilization %
    df["prev_utilization"] = np.where(
        df["lag_1_budget"] > 0,
        (df["lag_1_expense"] / df["lag_1_budget"]) * 100.0,
        100.0
    )

    # Feature 8 & 9: Month seasonality (Cyclical sin/cos)
    df["month_sin"] = np.sin(2 * np.pi * df["month"] / 12.0)
    df["month_cos"] = np.cos(2 * np.pi * df["month"] / 12.0)

    # Fill initial NaNs with available backwards/forward fill
    df = df.bfill().ffill()

    feature_cols = [
        "lag_1_expense",
        "lag_2_expense",
        "lag_3_expense",
        "lag_1_budget",
        "rolling_3m_avg",
        "rolling_6m_avg",
        "prev_utilization",
        "month_sin",
        "month_cos"
    ]

    X = df[feature_cols]
    y_expense = df["expense"]
    y_budget = df["budget"]

    return df, X, y_expense, y_budget

def train_and_evaluate(X, y):
    """
    Chronological train/test split (80/20).
    Trains RandomForestRegressor and computes MAE and RMSE.
    """
    n_samples = len(X)
    split_idx = max(int(n_samples * 0.8), 1)

    X_train, X_test = X.iloc[:split_idx], X.iloc[split_idx:]
    y_train, y_test = y.iloc[:split_idx], y.iloc[split_idx:]

    rf = RandomForestRegressor(n_estimators=100, max_depth=6, random_state=42)
    rf.fit(X_train, y_train)

    if len(X_test) > 0 and len(y_test) > 0:
        y_pred = rf.predict(X_test)
        mae = float(mean_absolute_error(y_test, y_pred))
        rmse = float(np.sqrt(mean_squared_error(y_test, y_pred)))
    else:
        # Fallback evaluation on training set if very few samples
        y_pred = rf.predict(X_train)
        mae = float(mean_absolute_error(y_train, y_pred))
        rmse = float(np.sqrt(mean_squared_error(y_train, y_pred)))

    return rf, mae, rmse

# =====================================================================
# REST ENDPOINTS
# =====================================================================

@app.route("/", methods=["GET"])
@app.route("/health", methods=["GET"])
def health():
    return jsonify({
        "status": "UP",
        "service": "Fynora AI Budget Forecasting Service",
        "algorithm": "Random Forest Regressor (scikit-learn)",
        "timestamp": datetime.now().isoformat()
    })

@app.route("/api/forecast/predict", methods=["POST"])
def predict():
    """
    Endpoint accepting company expense & budget history.
    Returns Next Month's Predicted Budget, Expected Expenses, MAE, RMSE,
    and Category-wise breakdown.
    """
    try:
        body = request.get_json(force=True) or {}
        monthly_data = body.get("monthlyData", [])
        categories = body.get("categories", [])
        current_company_budget = float(body.get("currentBudget", 0))

        # Check for insufficient historical data
        if not monthly_data or len(monthly_data) < 4:
            return jsonify({
                "status": "INSUFFICIENT_DATA",
                "message": "Insufficient historical data to generate a reliable prediction. Please record more monthly expenses.",
                "dataPoints": len(monthly_data),
                "minRequired": 4,
                "currentBudget": current_company_budget
            }), 200

        # Build feature matrix
        df, X, y_expense, y_budget = build_feature_dataset(monthly_data)
        if X is None:
            return jsonify({
                "status": "INSUFFICIENT_DATA",
                "message": "Insufficient historical data to generate a reliable prediction. Please record more monthly expenses.",
                "dataPoints": len(monthly_data),
                "minRequired": 4
            }), 200

        # Train Random Forest Regressors
        rf_expense, mae_expense, rmse_expense = train_and_evaluate(X, y_expense)
        rf_budget, mae_budget, rmse_budget = train_and_evaluate(X, y_budget)

        # Prepare feature vector for NEXT month
        last_row = df.iloc[-1]
        next_month = (int(last_row["month"]) % 12) + 1
        next_features = pd.DataFrame([{
            "lag_1_expense": float(last_row["expense"]),
            "lag_2_expense": float(last_row["lag_1_expense"]),
            "lag_3_expense": float(last_row["lag_2_expense"]),
            "lag_1_budget": float(last_row["budget"]),
            "rolling_3m_avg": float(df["expense"].tail(3).mean()),
            "rolling_6m_avg": float(df["expense"].tail(6).mean()),
            "prev_utilization": float(
                (last_row["expense"] / max(last_row["budget"], 1)) * 100.0
            ),
            "month_sin": np.sin(2 * np.pi * next_month / 12.0),
            "month_cos": np.cos(2 * np.pi * next_month / 12.0)
        }])

        pred_expense = float(rf_expense.predict(next_features)[0])
        pred_budget_raw = float(rf_budget.predict(next_features)[0])

        # A prudent budget buffer (e.g. 10% safety margin over predicted expenses)
        recommended_budget = max(pred_budget_raw, pred_expense * 1.10)
        recommended_budget = round(recommended_budget, 2)
        pred_expense = round(pred_expense, 2)

        baseline_budget = current_company_budget if current_company_budget > 0 else float(last_row["budget"])
        budget_change_pct = (
            ((recommended_budget - baseline_budget) / baseline_budget) * 100.0
            if baseline_budget > 0 else 0.0
        )

        # Feature Importances from Random Forest
        feature_names = list(X.columns)
        importances = [
            {"feature": name, "importance": round(float(imp), 4)}
            for name, imp in zip(feature_names, rf_expense.feature_importances_)
        ]
        importances = sorted(importances, key=lambda x: x["importance"], reverse=True)

        # Category-wise predictions
        category_forecasts = []
        raw_cat_history = body.get("categoryHistory", {})
        for cat in categories:
            cid = str(cat.get("categoryId", ""))
            cname = cat.get("name", f"Category #{cid}")
            cur_cat_b = float(cat.get("currentBudget", 0))

            cat_points = raw_cat_history.get(cid, [])
            if len(cat_points) >= 3:
                c_expenses = [float(p.get("expense", 0)) for p in cat_points]
                c_budgets = [float(p.get("budget", 0)) for p in cat_points]
                c_pred_exp = round(float(np.mean(c_expenses[-3:]) * 1.05), 2)
                c_rec_b = round(max(c_pred_exp * 1.15, np.mean(c_budgets[-3:])), 2)
                hist_exp = round(float(sum(c_expenses)), 2)
            else:
                c_pred_exp = round(cur_cat_b * 0.85, 2)
                c_rec_b = round(cur_cat_b * 1.08 if cur_cat_b > 0 else 25000, 2)
                hist_exp = round(float(cat.get("historicalExpense", 0)), 2)

            category_forecasts.append({
                "categoryId": cat.get("categoryId"),
                "categoryName": cname,
                "currentBudget": cur_cat_b,
                "historicalExpenses": hist_exp,
                "predictedExpenses": c_pred_exp,
                "recommendedBudget": c_rec_b,
                "variance": round(c_rec_b - cur_cat_b, 2),
                "variancePct": round(((c_rec_b - cur_cat_b) / cur_cat_b * 100.0) if cur_cat_b > 0 else 0.0, 1)
            })

        return jsonify({
            "status": "SUCCESS",
            "algorithm": "Random Forest Regressor",
            "modelEvaluations": {
                "mae": round(mae_expense, 2),
                "rmse": round(rmse_expense, 2),
                "dataPointsEvaluated": len(df),
                "trainTestSplit": "80% Chronological Train / 20% Test",
                "treesCount": 100
            },
            "featureImportance": importances[:5],
            "forecast": {
                "currentBudget": round(baseline_budget, 2),
                "predictedBudget": recommended_budget,
                "expectedExpenses": pred_expense,
                "predictedBudgetChange": round(recommended_budget - baseline_budget, 2),
                "predictedBudgetChangePct": round(budget_change_pct, 1),
                "recommendation": (
                    f"Recommended budget increase of {abs(budget_change_pct):.1f}%"
                    if budget_change_pct > 0 else
                    f"Recommended budget reduction of {abs(budget_change_pct):.1f}%"
                )
            },
            "categoryForecasts": category_forecasts
        }), 200

    except Exception as e:
        return jsonify({
            "status": "ERROR",
            "error": str(e),
            "message": "Failed to compute Random Forest prediction"
        }), 500

if __name__ == "__main__":
    port = int(os.environ.get("PORT", 5001))
    print(f"Starting Fynora AI Budget Forecasting Service on port {port}...")
    app.run(host="0.0.0.0", port=port, debug=False)
