const backendDestination = process.env.BACKEND_DESTINATION || 'http://localhost:8080';

/** @type {import('next').NextConfig} */
const nextConfig = {
  async rewrites() {
    return [
      {
        source: '/api/:path*',
        destination: `${backendDestination}/:path*`
      }
    ];
  },
  output: 'export'
};

export default nextConfig;
