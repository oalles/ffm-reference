"""Minimal pymodbus TCP server for benchmarks."""
import argparse
from pymodbus.datastore import (
    ModbusDeviceContext,
    ModbusSequentialDataBlock,
    ModbusServerContext,
)
from pymodbus.server import StartTcpServer

parser = argparse.ArgumentParser()
parser.add_argument("--host", default="0.0.0.0")
parser.add_argument("--port", type=int, default=5020)
args = parser.parse_args()

# 10000 registers/coils initialized to 0
block = ModbusSequentialDataBlock(0, [0] * 10000)
device = ModbusDeviceContext(
    di=ModbusSequentialDataBlock(0, [0] * 10000),
    co=ModbusSequentialDataBlock(0, [0] * 10000),
    ir=ModbusSequentialDataBlock(0, [0] * 10000),
    hr=ModbusSequentialDataBlock(0, [0] * 10000),
)
context = ModbusServerContext(devices=device, single=True)

print(f"Starting pymodbus TCP server on {args.host}:{args.port}", flush=True)
StartTcpServer(context=context, address=(args.host, args.port))
