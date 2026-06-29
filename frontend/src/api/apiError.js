export function getApiErrorMessage(error, fallback) {
  const data = error.response?.data;
  const fieldMessages = data?.campos ? Object.values(data.campos).filter(Boolean) : [];
  if (fieldMessages.length > 0) return fieldMessages.join(' · ');
  return data?.message || fallback;
}
