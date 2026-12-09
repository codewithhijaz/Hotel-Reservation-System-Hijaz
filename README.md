Flood Probability Prediction Using Machine Learning with Python
Project Report — ML Pipeline, Evaluation, Interactive Risk Map & Cloud Deployment
Educational prototype notice: The CSV files used in this project are synthetic demonstration data created so the project runs immediately for learning and testing. They are not real flood observations or official Kaggle data, and the map coordinates are illustrative overlays. This prototype must not be used for real flood forecasting or emergency decisions.
Table of Contents
1.	Introduction
2.	Problem Definition and Objectives
3.	Approach (Theoretical and Programming)
4.	Libraries Used
5.	Dataset Description
6.	Random Forest Regression – Theory
7.	Implementation Using Python
8.	Evaluation Metrics and Results
9.	Feature Importance Analysis
10.	Interactive Web Dashboard and Risk Map
11.	Project Architecture and File Inventory
12.	Local Setup and Cloud Deployment
13.	Advantages and Limitations of the Project
14.	Future Enhancements
15.	Conclusion
1. Introduction
Machine Learning (ML) is a field of study that develops algorithms and models that allow computers to learn from data and make predictions or decisions without being explicitly programmed. It is a subset of Artificial Intelligence and is commonly divided into supervised learning, unsupervised learning, reinforcement learning and deep learning.
This project uses supervised learning. Each input record (a set of 20 indicators) is paired with a known target value (FloodProbability), and the model learns a mapping function that predicts the target for new, unseen inputs. Because the target is a continuous number rather than a class label, the task is a regression problem.
The Flood Probability Prediction Project is an end-to-end Python application that estimates a continuous FloodProbability score from 20 environmental, drainage-infrastructure and socio-governance indicators. It covers exploratory data analysis, a serialized scikit-learn Random Forest regression pipeline, standalone evaluation, and a custom-themed Streamlit dashboard with live sliders, risk tiering, feature-importance analytics and interactive PyDeck maps.
Project at a Glance
Item	Value
Training / test rows	1,200 / 300
Input features	20 (numeric scale 0–100)
Target	FloodProbability (continuous, 0.3235 – 0.6980)
Model	RandomForestRegressor (100 trees)
Holdout MAE / RMSE	0.0360 / 0.0448
Holdout R²	0.4985
Interface	Streamlit + PyDeck
2. Problem Definition and Objectives
Problem statement: Given 20 numeric indicators describing climate, drainage infrastructure, land use and governance, predict a continuous flood probability score for an area.
Problem type: Supervised regression.
Objectives
•	Explore the dataset to understand its structure, quality and statistics.
•	Train and persist a Random Forest regression model with consistent feature ordering.
•	Evaluate the model on a reproducible 20% holdout split using MAE, RMSE and R².
•	Provide an interactive dashboard where users adjust inputs and see live predictions, risk tiers and a geospatial risk map.
•	Document a path for deployment on GitHub and Streamlit Community Cloud.
3. Approach
The project follows the standard ML workflow: define the problem, gather and explore data, split the dataset, select an algorithm, train, test, evaluate, iterate and deploy.
3.1 Theoretical Approach Mapped to This Project
ML Step	How it is done in this project
Define the problem	Regression of FloodProbability from 20 indicators
Gather and explore data	explore_data.py prints rows, info, null counts, statistics, shape and column names
Pre-process	id column dropped; numeric missing values imputed with medians (none were missing)
Split the dataset	80/20 train-test split with random_state=42 (960 train / 240 test rows)
Select algorithm	RandomForestRegressor, chosen for non-linear relationships and built-in feature importance
Train the model	100 trees fitted in train_model.py
Test and evaluate	evaluate_model.py reports MAE, RMSE and R² on the holdout set
Iterate and improve	Planned: benchmark gradient-boosting models and real data
Deploy	Streamlit dashboard hosted on Streamlit Community Cloud
3.2 Programming Approach
1.	Import the required libraries (pandas, scikit-learn, joblib, etc.).
2.	Import the dataset (dataset/train.csv) into a pandas DataFrame.
3.	Check for null values and impute numeric columns with the median.
4.	Assign independent variables (20 features) and the dependent variable (FloodProbability).
5.	Split the data into training and testing sets (80/20).
6.	Fit the Random Forest model on the training set.
7.	Compute regression metrics (MAE, RMSE, R²) on the test set.
8.	Save the model bundle and serve predictions through the web app.
Feature scaling is not required here because Random Forest is tree-based and all features are already on a common 0–100 scale.
4. Libraries Used
Library	Purpose in this project
pandas	Loading CSV files, inspecting data, imputing missing values
NumPy	Numerical operations and array handling
scikit-learn	RandomForestRegressor, train/test split, MAE/RMSE/R² metrics (version pinned to 1.6.1)
Matplotlib	Static charts such as the feature-importance and distribution plots
joblib	Serializing and loading the trained model bundle
Streamlit	Web dashboard with sliders, tabs, presets and metrics
Altair	Top-10 feature importance bar chart in the app
PyDeck	Interactive 2D and 3D geospatial risk maps
5. Dataset Description
The training file dataset/train.csv has 1,200 rows and 22 columns (an id column, 20 predictors and the target) with 0 missing values. The test file dataset/test.csv has 300 rows and 21 columns and contains no target column.
All 20 predictors are numeric scores from 0 to 100. The target FloodProbability ranges from 0.3235 to 0.6980.
Target statistic	Value
Minimum	0.3235
Maximum	0.6980
Mean	0.4989
Median	0.5007
Standard deviation	0.0615
5.1 Feature Taxonomy
Domain category	Input features (scale 0–100)
Climate and Hydrology (6)	MonsoonIntensity, ClimateChange, Watersheds, Siltation, Landslides, CoastalVulnerability
Drainage and Infrastructure (6)	TopographyDrainage, RiverManagement, DamsQuality, DrainageSystems, DeterioratingInfrastructure, IneffectiveDisasterPreparedness
Land Use and Governance (8)	Deforestation, Urbanization, AgriculturalPractices, Encroachments, PopulationScore, WetlandLoss, InadequatePlanning, PoliticalFactors
5.2 Calibrated Risk Tiers
To make the continuous output easier to interpret, the dashboard maps predictions to tiers calibrated on the dataset distribution:
Tier	FloodProbability range	Colour
Low Risk	below 0.46	Green
Moderate Risk	0.46 to 0.54	Amber
High Risk	0.54 and above	Red
5.3 Real-Data Upgrade Path
The synthetic files can be replaced with the official Kaggle Playground Series S4E5 dataset. Keep the FloodProbability column in train.csv and re-run python train_model.py to retrain.
6. Random Forest Regression – Theory
Random Forest belongs to the ensemble learning family. It combines many decision trees, and each tree contributes to the final prediction through voting (classification) or averaging (regression).
Each tree is trained on a different bootstrap sample of the training data (sampling with replacement), which introduces diversity and reduces the risk of overfitting. At each node, only a random subset of features is considered for the best split, so every tree has its own structure and no single feature dominates. For regression, the final prediction is the average of all tree predictions.
6.1 Advantages
•	Robustness: less prone to overfitting than a single decision tree.
•	Feature importance: gives a relative contribution score for each feature, which supports interpretation.
•	Non-linearity: captures complex non-linear relationships and feature interactions.
•	Little pre-processing: no feature scaling needed, which suits 0–100 indicator data.
6.2 Limitations
•	Interpretability: the ensemble as a whole is hard to explain for individual predictions.
•	Computational cost: many trees or high-dimensional data increase training and evaluation time.
•	Extrapolation: predictions are averages of training targets, so the model cannot predict beyond the range it has seen.
6.3 Why It Fits This Project
The 20 indicators interact in non-linear ways (for example, heavy monsoon intensity combined with poor drainage), the dataset is small and tabular, and stakeholders benefit from knowing which factors matter most. Random Forest meets all three needs without heavy tuning.
6.4 Model Configuration
Parameter	Value
n_estimators	100
random_state	42
n_jobs	-1 (use all CPU cores)
Split	80% train (960 rows) / 20% test (240 rows)
The model is saved as a dictionary bundle {"model", "features", "defaults"} in model/flood_model.pkl (about 8.76 MB). Storing the exact feature order and the training medians guarantees that inference code uses the same column ordering as training and has fallback values.
7. Implementation Using Python
The code below is a simplified illustration of the training stage, consistent with the pipeline described above.
Importing Required Libraries
import pandas as pd
import joblib
from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestRegressor
from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score
Importing and Preparing the Dataset
data = pd.read_csv('dataset/train.csv')
data = data.drop(columns=['id'])
data = data.fillna(data.median(numeric_only=True))

x = data.drop(columns=['FloodProbability'])
y = data['FloodProbability']
Splitting the Dataset
x_train, x_test, y_train, y_test = train_test_split(
    x, y, test_size=0.2, random_state=42)
Fitting the Random Forest Regressor
model = RandomForestRegressor(n_estimators=100, random_state=42, n_jobs=-1)
model.fit(x_train, y_train)
y_pred = model.predict(x_test)
Evaluation and Saving the Model
mae  = mean_absolute_error(y_test, y_pred)
rmse = mean_squared_error(y_test, y_pred) ** 0.5
r2   = r2_score(y_test, y_pred)
print(mae, rmse, r2)

joblib.dump({
    'model': model,
    'features': list(x.columns),
    'defaults': x.median().to_dict()
}, 'model/flood_model.pkl')
The Four Pipeline Stages
Stage	Script	What it does
1. Data exploration	explore_data.py	Inspects shape, column types, missing values and summary statistics of dataset/train.csv
2. Model training	train_model.py	Drops id, imputes medians, splits 80/20, fits the 100-tree model, prints MAE/RMSE/R² and saves the bundle
3. Standalone evaluation	evaluate_model.py	Loads the saved bundle and data from root or subfolder paths, reproduces the holdout split and reports metrics
4. Web and map UI	app.py	Serves the Streamlit dashboard with live predictions, presets, maps and charts
8. Evaluation Metrics and Results
Because this is a regression problem, classification metrics such as accuracy, precision, recall and the confusion matrix do not apply. Instead, the model is judged by how far its predicted values are from the true values.
•	MAE (Mean Absolute Error): the average absolute difference between predicted and actual values.
•	RMSE (Root Mean Squared Error): the square root of the mean squared error; it penalizes large errors and is in the same units as the target.
•	R² score: the proportion of variance in the target explained by the model; 1 indicates a perfect fit.
Metric	Holdout result	Interpretation
MAE	0.0360	Average error of about 3.6 percentage points on the FloodProbability scale
RMSE	0.0448	Well below the target standard deviation of 0.0615
R²	0.4985	Explains about 49.85% of the variance on the 1,200-row synthetic holdout split
Discussion: Both MAE and RMSE are smaller than the target's standard deviation (0.0615), so the model clearly beats a naive predictor that always outputs the mean. An R² of about 0.50 indicates moderate explanatory power: half of the variance remains unexplained. This is acceptable for a synthetic demonstration dataset, but it also shows there is room to improve through real data, feature engineering and model tuning.
9. Feature Importance Analysis
Random Forest provides an importance score per feature. The top 10 drivers of the model are:
Rank	Feature	Importance
1	MonsoonIntensity	0.1160
2	WetlandLoss	0.0762
3	ClimateChange	0.0743
4	Siltation	0.0664
5	InadequatePlanning	0.0629
6	DrainageSystems	0.0603
7	Deforestation	0.0555
8	DeterioratingInfrastructure	0.0541
9	IneffectiveDisasterPreparedness	0.0505
10	TopographyDrainage	0.0475
Insights
•	MonsoonIntensity is the single strongest driver, with a clear lead over the next feature.
•	The remaining top features mix climate (ClimateChange, Siltation), environmental degradation (WetlandLoss, Deforestation) and human or governance factors (InadequatePlanning, DeterioratingInfrastructure, IneffectiveDisasterPreparedness).
•	Importance is spread fairly evenly across many features, which is typical of a synthetic dataset and explains why no small subset of features gives a very high R².
The target distribution is roughly bell-shaped, centred near 0.50, and the Low (below 0.46) and High (0.54 and above) thresholds split it into three tiers.
10. Interactive Web Dashboard and Risk Map
The Streamlit app (app.py) uses a dark oceanic theme defined in .streamlit/config.toml (primary #0ea5e9, background #0b1120, secondary #111827, text #f1f5f9).
•	Grouped live sliders and presets: all 20 features (0–100) are organized into three tabs (Climate and Hydrology, Drainage and Infrastructure, Land Use and Governance). Sidebar buttons apply Median, Low and High scenario presets.
•	Calibrated risk tiering: the prediction is shown with its tier (green, amber or red), its difference from the dataset median (0.5007) and a normalized progress bar.
•	PyDeck map (2D and 3D): two scopes are offered. Local Risk Sectors shows 13 colour-coded sectors around a selected basin or custom latitude/longitude. All Demo Basins compares Mumbai, Chennai, Assam, Kolkata, Dhaka and New Orleans at once. Users can toggle between 2D scatter markers and 3D extruded columns, with hover tooltips.
•	Explainability and zone table: an Altair bar chart shows the top 10 influential features coloured by the current input value, alongside a live table of all mapped zone predictions.
11. Project Architecture and File Inventory
File / folder	Role	Key details
app.py	Streamlit web app	20 grouped sliders, live prediction, risk tiers, PyDeck map, Altair chart, zone table
train_model.py	Model training	Trains the 100-tree Random Forest and saves {"model", "features", "defaults"}
evaluate_model.py	Model evaluation	Path-safe script computing MAE, RMSE and R² on the 20% holdout split
explore_data.py	EDA script	Prints first rows, info, null counts, statistics, shape and column names
dataset/train.csv, test.csv	Synthetic data	1,200 × 22 (with target) and 300 × 21 (features only); 0 nulls
model/flood_model.pkl	Saved artifact	8.76 MB joblib pickle with model, feature order and training medians
.streamlit/config.toml	Custom theme	Oceanic dark theme
requirements.txt, .gitignore	Environment and deployment	Pins scikit-learn==1.6.1 plus pandas, numpy, matplotlib, streamlit, joblib, altair, pydeck; excludes .venv/ and caches
12. Local Setup and Cloud Deployment
12.1 Local Execution (Windows PowerShell)
cd C:\Users\hp\Downloads\Flood_Prediction_Project_Complete\Flood_Prediction_Project
python -m pip install -r requirements.txt
python explore_data.py          # Inspect dataset schema and statistics
python train_model.py           # Retrain model and save model/flood_model.pkl
python ..\evaluate_model.py     # Standalone MAE / RMSE / R2 evaluation
python -m streamlit run app.py  # Launch dashboard at http://localhost:8501
12.2 Cloud Deployment (GitHub + Streamlit Community Cloud)
1.	Upload to GitHub: create a repository (for example flood-prediction-app) and upload app.py, requirements.txt, .streamlit/, model/, dataset/, train_model.py and README.txt, excluding .venv/.
2.	Deploy on Streamlit Cloud: sign in at share.streamlit.io, select the repository and branch, set the main file path to app.py and click Deploy.
3.	Version safety: requirements.txt pins scikit-learn==1.6.1 so the cloud container matches the version that serialized flood_model.pkl.
13. Advantages and Limitations of the Project
Advantages
•	End-to-end: covers exploration, training, evaluation, visualization and deployment in one project.
•	Reproducible: fixed random seeds, a pinned scikit-learn version and a saved feature order.
•	Interactive: non-technical users can explore scenarios through sliders and maps.
•	Explainable: feature importance and risk tiers make results easier to interpret.
•	Easy to upgrade: real data can be swapped in without changing the code structure.
Limitations
•	Synthetic data: results do not reflect real flood behaviour.
•	Moderate accuracy: R² of 0.4985 leaves half of the variance unexplained.
•	Illustrative geography: map coordinates are offsets, not real GIS boundaries or gauge locations.
•	Single model: only Random Forest is evaluated; no hyperparameter tuning or cross-validation is reported.
•	Not for operational use: unsuitable for real forecasting or emergency decisions.
14. Future Enhancements
•	Real data and benchmarking: use the Kaggle S4E5 dataset and compare HistGradientBoosting, XGBoost and LightGBM with Random Forest.
•	Hyperparameter tuning: apply grid or random search with cross-validation instead of a single holdout split.
•	True geospatial telemetry: connect real river-basin GIS boundaries, rainfall APIs or gauge coordinates so map pins reflect observations.
•	Batch CSV inference: add an st.file_uploader tab to score multi-row files such as test.csv and export downloadable prediction CSVs.
•	Monitoring: track model performance over time and retrain as new data arrives.
15. Conclusion
This project shows a complete machine learning workflow in Python: a clearly defined regression problem, structured data exploration, a Random Forest model trained on an 80/20 split, evaluation with MAE (0.0360), RMSE (0.0448) and R² (0.4985), and deployment as an interactive Streamlit dashboard with geospatial risk maps. MonsoonIntensity, WetlandLoss and ClimateChange emerge as the most influential features.
The model's moderate R² and the synthetic nature of the data mean the system is best seen as a learning prototype. Replacing the data with real observations, benchmarking stronger algorithms and integrating real geospatial sources are the natural next steps toward a more reliable flood-risk tool.
