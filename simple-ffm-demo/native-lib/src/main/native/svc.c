#include "svc.h"
#include <stdlib.h>
#include <stdio.h>
#include <string.h>

struct svc_ctx {
  int dummy;
};

svc_ctx* svc_create(void) {
  svc_ctx* ctx = (svc_ctx*)calloc(1, sizeof(svc_ctx));
  return ctx;
}

void svc_destroy(svc_ctx* ctx) {
  free(ctx);
}

int svc_add(svc_ctx* ctx, int a, int b, int* out_sum) {
  (void)ctx;
  if (!out_sum) return SVC_E_NULL;
  long long tmp = (long long)a + (long long)b;
  if (tmp < -2147483648LL || tmp > 2147483647LL) return SVC_E_RANGE;
  *out_sum = (int)tmp;
  return SVC_OK;
}

int svc_format_result(svc_ctx* ctx, int value, char* out_buffer, size_t out_buffer_len) {
  (void)ctx;
  if (!out_buffer) return SVC_E_NULL;
  if (out_buffer_len == 0) return SVC_E_BUFFER_TOO_SMALL;
  int needed = snprintf(NULL, 0, "result=%d", value);
  if (needed < 0) return SVC_E_RANGE;
  if ((size_t)(needed + 1) > out_buffer_len) return SVC_E_BUFFER_TOO_SMALL;
  snprintf(out_buffer, out_buffer_len, "result=%d", value);
  return SVC_OK;
}

int svc_make_point(svc_ctx* ctx, int x, int y, svc_point* out_point) {
  (void)ctx;
  if (!out_point) return SVC_E_NULL;
  out_point->x = x;
  out_point->y = y;
  return SVC_OK;
}

int svc_point_sum(svc_ctx* ctx, const svc_point* p, int* out_sum) {
  (void)ctx;
  if (!p || !out_sum) return SVC_E_NULL;

  long long tmp = (long long)p->x + (long long)p->y;
  if (tmp < -2147483648LL || tmp > 2147483647LL) return SVC_E_RANGE;
  *out_sum = (int)tmp;
  return SVC_OK;
}

int svc_fill_vec8(svc_ctx* ctx, int start, svc_vec8* out_vec) {
  (void)ctx;
  if (!out_vec) return SVC_E_NULL;
  if (start > 2147483647 - 7) return SVC_E_RANGE;
  out_vec->count = 8;
  for (int i = 0; i < 8; i++) {
    out_vec->values[i] = start + i;
  }
  return SVC_OK;
}

int svc_apply_int(svc_ctx* ctx, int value, svc_int_callback cb, void* user_data, int* out_value) {
  (void)ctx;
  (void)user_data;
  if (!cb || !out_value) return SVC_E_NULL;
  *out_value = cb(value, user_data);
  return SVC_OK;
}

const char* svc_version(void) {
  return "svc/1.0.0";
}
