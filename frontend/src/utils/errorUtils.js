export function extractApiError(error) {
  const response = error?.response;
  const data = response?.data;

  if (data && typeof data === 'object') {
    const fieldErrors = data.errors && typeof data.errors === 'object' ? data.errors : {};
    return {
      status: response.status,
      code: data.code || 'API_ERROR',
      message: data.message || getDefaultStatusMessage(response.status),
      errors: fieldErrors,
    };
  }

  if (error?.code === 'ERR_NETWORK' || !response) {
    return {
      status: 0,
      code: 'NETWORK_ERROR',
      message: 'Không thể kết nối đến máy chủ. Vui lòng kiểm tra kết nối mạng và thử lại.',
      errors: {},
    };
  }

  return {
    status: response.status,
    code: 'UNKNOWN_ERROR',
    message: getDefaultStatusMessage(response.status),
    errors: {},
  };
}

function getDefaultStatusMessage(status) {
  switch (status) {
    case 400:
      return 'Dữ liệu gửi lên không hợp lệ.';
    case 401:
      return 'Phiên đăng nhập đã hết hạn hoặc thông tin xác thực không đúng.';
    case 403:
      return 'Bạn không có quyền thực hiện thao tác này.';
    case 404:
      return 'Không tìm thấy dữ liệu yêu cầu.';
    case 409:
      return 'Dữ liệu bị trùng lặp hoặc xung đột.';
    case 429:
      return 'Bạn thao tác quá nhanh. Vui lòng thử lại sau.';
    case 503:
      return 'Dịch vụ hiện tạm thời không khả dụng.';
    default:
      return 'Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.';
  }
}
