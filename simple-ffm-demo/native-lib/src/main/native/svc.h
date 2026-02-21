#pragma once
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
    extern "C" {
#endif

typedef struct svc_ctx svc_ctx;

/* Complex native types (learning examples) */
typedef struct {
  int x;
  int y;
} svc_point;

typedef struct {
  int count;
  int values[8];
} svc_vec8;

typedef int (*svc_int_callback)(int value, void* user_data);

/* 0 = OK, <0 = error */
enum {
  SVC_OK = 0,
  SVC_E_NULL = -1,
  SVC_E_RANGE = -2,
  SVC_E_BUFFER_TOO_SMALL = -3
};

/* Lifecycle */
svc_ctx* svc_create(void);
void svc_destroy(svc_ctx* ctx);

/* Operations */
int svc_add(svc_ctx* ctx, int a, int b, int* out_sum);
int svc_format_result(svc_ctx* ctx, int value, char* out_buffer, size_t out_buffer_len);

/* Complex type operations */
int svc_make_point(svc_ctx* ctx, int x, int y, svc_point* out_point);
int svc_point_sum(svc_ctx* ctx, const svc_point* p, int* out_sum);
int svc_fill_vec8(svc_ctx* ctx, int start, svc_vec8* out_vec);
int svc_apply_int(svc_ctx* ctx, int value, svc_int_callback cb, void* user_data, int* out_value);

/* Metadata */
const char* svc_version(void);

#ifdef __cplusplus
}
#endif
