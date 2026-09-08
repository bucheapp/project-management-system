export const toResourceUrl = (dir: string, url: string): string => {
  if (url.startsWith("https")) {
    return url;
  }

  return `http://localhost:8080/resource/${dir}${url}`;
};