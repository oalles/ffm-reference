CC ?= cc
CFLAGS ?= -O2 -fPIC -Isrc/main/native
SRC := src/main/native/svc.c

UNAME_S := $(shell uname -s 2>/dev/null)

ifeq ($(UNAME_S),Darwin)
  LIB := libsvc.dylib
  LDFLAGS := -shared
else ifeq ($(UNAME_S),Linux)
  LIB := libsvc.so
  LDFLAGS := -shared
else ifneq ($(UNAME_S),)
  $(warning Unsupported platform "$(UNAME_S)" — defaulting to Windows conventions)
  LIB := svc.dll
  LDFLAGS := -shared
else
  $(warning Could not detect platform — defaulting to Windows conventions)
  LIB := svc.dll
  LDFLAGS := -shared
endif

.PHONY: all clean

all: $(LIB)

$(LIB): $(SRC) src/main/native/svc.h
	$(CC) $(CFLAGS) $(LDFLAGS) -o $@ $(SRC)

clean:
	rm -f libsvc.so libsvc.dylib svc.dll