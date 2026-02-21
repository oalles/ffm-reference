FROM python:3.12-slim
RUN pip install --no-cache-dir pymodbus==3.12.0
COPY server.py /server.py
ENTRYPOINT ["python", "/server.py"]
