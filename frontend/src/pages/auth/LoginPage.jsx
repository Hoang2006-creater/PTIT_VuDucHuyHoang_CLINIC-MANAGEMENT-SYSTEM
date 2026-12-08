import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { HeartPulse, LogIn } from 'lucide-react';
import { authService } from '../../services/authService';
import { useAuthStore } from '../../store/authStore';
import { useToastStore } from '../../store/toastStore';
import { extractApiError } from '../../utils/errorUtils';
import { getDefaultDashboardPath } from '../../constants/roles';
import { ROUTES } from '../../constants/routes';
import { Input } from '../../components/ui/Input';
import { Button } from '../../components/ui/Button';
import { ErrorMessage } from '../../components/ui/ErrorMessage';

export function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const setSession = useAuthStore((state) => state.setSession);
  const addToast = useToastStore((state) => state.addToast);
  const [serverError, setServerError] = useState('');

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: {
      email: '',
      password: '',
    },
  });

  const onSubmit = async (values) => {
    setServerError('');
    try {
      const response = await authService.login({
        email: values.email.trim(),
        password: values.password,
      });

      const authData = response?.data;
      setSession({
        accessToken: authData.accessToken,
        user: authData.user,
      });

      addToast({
        type: 'success',
        title: 'Đăng nhập thành công',
        message: `Chào mừng ${authData.user.fullName}`,
      });

      const redirectPath =
        location.state?.from?.pathname || getDefaultDashboardPath(authData.user.roles);
      navigate(redirectPath, { replace: true });
    } catch (error) {
      const apiError = extractApiError(error);
      setServerError(apiError.message);
    }
  };

  return (
    <div className="flex min-h-[calc(100vh-8rem)] items-center justify-center px-4 py-12">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
        <div className="mb-6 text-center">
          <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-xl bg-primary-50 text-primary">
            <HeartPulse className="h-6 w-6" aria-hidden="true" />
          </div>
          <h1 className="text-2xl font-bold text-ink">Đăng nhập ClinicCare AI</h1>
          <p className="mt-1 text-sm text-slate-600">
            Nhập thông tin tài khoản để truy cập hệ thống phòng khám
          </p>
        </div>

        {serverError && (
          <div className="mb-5">
            <ErrorMessage title="Đăng nhập thất bại" message={serverError} />
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
          <Input
            label="Email"
            type="email"
            autoComplete="email"
            placeholder="name@example.com"
            required
            error={errors.email?.message}
            {...register('email', {
              required: 'Vui lòng nhập email',
              pattern: {
                value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
                message: 'Định dạng email không hợp lệ',
              },
            })}
          />

          <Input
            label="Mật khẩu"
            type="password"
            autoComplete="current-password"
            placeholder="Nhập mật khẩu"
            required
            error={errors.password?.message}
            {...register('password', {
              required: 'Vui lòng nhập mật khẩu',
            })}
          />

          <Button type="submit" isLoading={isSubmitting} className="w-full" size="lg">
            <LogIn className="h-4 w-4" aria-hidden="true" />
            Đăng nhập
          </Button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-600">
          Chưa có tài khoản bệnh nhân?{' '}
          <Link to={ROUTES.REGISTER} className="font-semibold text-primary hover:underline">
            Đăng ký ngay
          </Link>
        </p>
      </div>
    </div>
  );
}
